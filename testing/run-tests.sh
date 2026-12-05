#!/bin/bash
# Builds the API against the real distco-common model + AgentService interface (third-party libs replaced by the
# minimal stand-ins in ./stubs), deploys it with a fake in-memory AgentService on Tomcat 10.1 or 11, and runs the HTTP suite.
#
# Needs: JDK 17+, Tomcat 10.1 or 11 (CATALINA_HOME, default /usr/share/tomcat10; TC_CONF = its conf dir, default /etc/tomcat10), jackson-databind/core/annotations jars
#        (Debian/Ubuntu: apt install tomcat10 libjackson2-databind-java), python3 + `pip install requests`.
set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; T="$ROOT/testing"; W="${WORK:-/tmp/distco-test}"
TC_HOME="${CATALINA_HOME:-/usr/share/tomcat10}"; PORT="${PORT:-8080}"
J=/usr/share/java; JACKSON="$(ls $J/jackson-databind-2*.jar | head -1):$(ls $J/jackson-core-2*.jar | head -1):$(ls $J/jackson-annotations-2*.jar | head -1)"
SERVLET="$TC_HOME/lib/servlet-api.jar"

rm -rf "$W"; mkdir -p "$W/out/stubs" "$W/out/common" "$W/out/domain" "$W/out/api" "$W/out/test"
echo "== compile stand-ins";                 javac -nowarn -d "$W/out/stubs"  $(find $T/stubs -name '*.java')
echo "== compile REAL distco-common";        javac -nowarn -cp "$W/out/stubs" -d "$W/out/common" $(find $ROOT/distco-common/src/main/java -name '*.java')
echo "== compile REAL AgentService";         javac -nowarn -cp "$W/out/stubs:$W/out/common" -d "$W/out/domain" $ROOT/distco-domain/src/main/java/com/techducat/distco/service/AgentService.java
CP="$W/out/stubs:$W/out/common:$W/out/domain:$SERVLET:$JACKSON"
echo "== compile distco-api";                javac -Xlint:all -Xlint:-processing -Xlint:-serial -cp "$CP" -d "$W/out/api" $(find $ROOT/distco-api/src/main/java -name '*.java')
echo "== compile Spring stand-ins + test harness";              javac -nowarn -cp "$CP:$W/out/api" -d "$W/out/test" $(find $T/test -name '*.java')
mkdir -p "$W/out/spring"; javac -nowarn -cp "$CP:$W/out/api:$W/out/test" -d "$W/out/spring" $(find $T/spring-stubs -name '*.java')

B="$W/tomcat"; mkdir -p $B/conf $B/logs $B/temp $B/work $B/webapps/distcow/WEB-INF/classes $B/webapps/distcow/WEB-INF/lib
cp -rL "${TC_CONF:-/etc/tomcat10}"/* $B/conf/
cp -r $W/out/api/* $W/out/test/* $W/out/common/* $W/out/domain/* $W/out/stubs/* $B/webapps/distcow/WEB-INF/classes/
cp ${JACKSON//:/ } $B/webapps/distcow/WEB-INF/lib/
cat > $B/webapps/distcow/WEB-INF/web.xml <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee" version="6.0">
  <listener><listener-class>com.techducat.distco.testharness.TestBootstrap</listener-class></listener>
  <servlet><servlet-name>api</servlet-name><servlet-class>com.techducat.distco.api.ApiServlet</servlet-class><load-on-startup>1</load-on-startup></servlet>
  <servlet-mapping><servlet-name>api</servlet-name><url-pattern>/api/*</url-pattern></servlet-mapping>
  <servlet><servlet-name>testlog</servlet-name><servlet-class>com.techducat.distco.testharness.TestBootstrap$LogServlet</servlet-class></servlet>
  <servlet-mapping><servlet-name>testlog</servlet-name><url-pattern>/testlog</url-pattern></servlet-mapping>
</web-app>
XML
# second context: the PRODUCTION web.xml, verbatim, with Spring stand-ins on the classpath
P=$B/webapps/distcow-prod; mkdir -p $P/WEB-INF/classes $P/WEB-INF/lib
cp -r $W/out/api/* $W/out/test/* $W/out/common/* $W/out/domain/* $W/out/stubs/* $W/out/spring/* $P/WEB-INF/classes/
cp ${JACKSON//:/ } $P/WEB-INF/lib/; cp $ROOT/distco-api/src/main/webapp/WEB-INF/*.xml $P/WEB-INF/
test -f $ROOT/distco-domain/src/main/resources/applicationContext.xml || { echo "FAIL: distco-domain has no applicationContext.xml (web.xml loads classpath:applicationContext.xml)"; exit 1; }
sed -i "s/port=\"8080\"/port=\"$PORT\"/" $B/conf/server.xml
export CATALINA_HOME="$TC_HOME" CATALINA_BASE="$B" JAVA_OPTS="-Djava.awt.headless=true"
pkill -f "catalina[.]base=$B" 2>/dev/null || true
setsid nohup "$TC_HOME/bin/catalina.sh" run > $B/logs/stdout.log 2>&1 < /dev/null &
for i in $(seq 1 40); do sleep 1; curl -s -m 2 -o /dev/null localhost:$PORT/distcow/api/v1/ping && break; done
grep -m1 "Server version name" $B/logs/stdout.log | sed 's/.*Server version name: */Tomcat: /'
sed "s#localhost:8080#localhost:$PORT#g" $T/tests/test_api.py > $W/test_api.py
set +e; python3 $W/test_api.py "$@"; RC=$?
echo "== production web.xml smoke test"; sed "s#localhost:8080#localhost:$PORT#g" $T/tests/test_smoke_prod_descriptor.py > $W/test_smoke.py; python3 $W/test_smoke.py || RC=1
grep -E "ERROR|SEVERE" $B/logs/catalina*.log | grep -i "distcow-prod\|ContextLoader\|filter" | head -5
echo "== server-side errors logged during the run (expected: none, apart from tests that deliberately cause them)"
grep -E "SEVERE|Exception" $B/logs/*.log | sed 's/^[^ ]* *//' | cut -c1-200 | sort | uniq -c | head
pkill -f "catalina[.]base=$B" 2>/dev/null
exit $RC
