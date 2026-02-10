#!/bin/bash
set -e
cd k12-webapp
mvn clean
cd ../k12-core
mvn clean
mvn install -DperformRelease=true
cd ../k12-formbox
mvn clean
mvn install -DperformRelease=true
cd ../k12-quiz
mvn clean
cd ..
mvn package

scp k12-webapp/target/k12-webapp-1.4-SNAPSHOT.war aceituno:
