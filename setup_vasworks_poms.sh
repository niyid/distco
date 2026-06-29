#!/bin/bash
# reorganize_web_projects.sh
# Moves Struts web projects into standard Maven layout

# List of web projects
WEB_PROJECTS=("techducat-common-web.struts" "techducat-tags")

for proj in "${WEB_PROJECTS[@]}"; do
    echo "Processing project: $proj"
    PROJ_DIR="$PWD/$proj"

    # Create Maven standard directories
    mkdir -p "$PROJ_DIR/src/main/java"
    mkdir -p "$PROJ_DIR/src/main/resources"
    mkdir -p "$PROJ_DIR/src/main/webapp"

    # Move old WEB-INF and JSP/HTML files to src/main/webapp
    if [ -d "$PROJ_DIR/WEB-INF" ]; then
        mv "$PROJ_DIR/WEB-INF" "$PROJ_DIR/src/main/webapp/"
    fi

    # Move other web files (JSP, HTML, CSS, JS) if they exist
    for ext in jsp html css js; do
        if compgen -G "$PROJ_DIR/*.$ext" > /dev/null; then
            mv "$PROJ_DIR/*.$ext" "$PROJ_DIR/src/main/webapp/"
        fi
    done

    echo "Project $proj reorganized to Maven standard layout."
done

echo "Done reorganizing all web projects."

