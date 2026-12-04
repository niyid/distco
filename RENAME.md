# Rename: ibedc → distco

Applied to every text file and every path: `ibedc`→`distco`, `Ibedc`→`Distco`, `IBEDC`→`DISTCO`
(Java packages `com.techducat.ibedc.*`→`com.techducat.distco.*`, Maven `com.ibedc`→`com.distco`, artifacts `ibedc-*`→`distco-*`,
bean id `ibedc.domain.context`→`distco.domain.context`, log appender/file, Android `applicationId`/package/app name, API classes, WAR `ibedcw`→`distcow`).

"Ibadan Disco" → "Power Distribution Company": your uploaded sources contained no such text. The company name now appears on the
app's login and home screens (`R.string.company_name`) and in the docs/POM name. (The only "Ibadan" anywhere was a fake district name in my test data; replaced.)

## Deliberately NOT renamed (live infrastructure — renaming would break a running system)
| Where | Value kept | Why |
|---|---|---|
| `distco-domain/.../application.properties` | `database.url=jdbc:mysql://localhost/ibedc…`, `database.username=ibedc` | the actual MySQL database / user names |
| same file | `application.securityId=ibedc` | the security-model application id; role rows in the database carry it |
| `AgentServiceImpl.java` (~line 2610) | `role.setApplication("ibedc")` | written into new user-role rows; must match the id above |
| `AgentServiceImpl.java` (~line 2427) | `/home/odada/data/ibedc/` | export directory on your server |
| `META-INF/persistence.xml` | persistence unit `ibedc-pu` | probably looked up by the (unavailable) `techducat-*` libraries using the security id; I could not verify, so I left it |

If you rename the database/user/security id yourself, change all of them together and migrate the role rows.

## Removed from the new tree
`ibedc-web-admin`, `ibedc-web-cbt`, `ibedc-web-mobile` (replaced by `distco-api` + the app), `ibedc-street-mapper`, `ibedc-network-latency`
(now screens in the app), `ibedc-ear` and the `ibedc` Eclipse project (nothing left to package as an EAR), all Eclipse metadata,
`*.bak` files and the stale compiled `bin/` folder.

## You must restore / do
* `application.properties`: I replaced these with `CHANGE_ME` so no live credentials ship in the zip — put your values back:
  `auth.ldap.username/password`, `database.password`, `mail.smtp.user/password`, `mail.sender.default`,
  `smssender.username/password/from`. **Rotate them anyway**: they were in the source you uploaded.
* `entityScanner.locationPatterns` still holds developer-workstation paths (`/home/odada/workspace/...`), now with the renamed module names.
* Merge your old parent pom into `pom.xml` (it was not in the upload).
