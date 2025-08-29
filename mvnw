#!/bin/sh
MVNW_REPOURL="https://repo.maven.apache.org/maven2"
BASE_DIR="$(cd "$(dirname "$0")"; pwd -P)"
WRAPPER_JAR="$BASE_DIR/.mvn/wrapper/maven-wrapper.jar"
WRAPPER_LAUNCHER="org.apache.maven.wrapper.MavenWrapperMain"

if [ -r "$WRAPPER_JAR" ]; then
  exec "$JAVA_HOME/bin/java" -Dmaven.repo.local="$BASE_DIR/.m2" -cp "$WRAPPER_JAR" $WRAPPER_LAUNCHER "$@"
else
  echo "Please install Maven and run: mvn $@"
fi
