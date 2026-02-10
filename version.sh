#!/bin/bash
version=$1
if [ ! $version ]; then
	echo "necesitas entregar una nueva version para la app."
	echo "uso: $0 nueva_version"
	exit 1
fi

if [[ ! "$version" =~ ^[0-9.]+(-SNAPSHOT)?$ ]]; then
	echo "necesitas entregar una nueva version para la app. Algo como 0.7.2 o 0.7.1-SNAPSHOT"
	echo "uso: $0 nueva_version"
	exit 1
fi

echo -n "Actualizando a version $version "

# los pom.xml
for filename in `find . -name 'pom.xml'`; do
	sed "/<groupId>cl\.k12<\/groupId>/,+1s/<version>[[:digit:].]\+\(-SNAPSHOT\)\?<\/version>/<version>$version<\/version>/" $filename > $filename.tmp
	mv $filename.tmp $filename
	echo -n "."
done

# los Modulos de App.
for filename in "./k12-webapp/src/main/java/cl/k12/webapp/services/K12Module.java" "./k12-sitecreator/src/main/java/cl/k12/sitecreator/services/SiteCreatorModule.java"; do
	sed "s/configuration\.add(SymbolConstants\.APPLICATION_VERSION, \"[[:digit:].]\+\(-SNAPSHOT\)\?\");/configuration.add(SymbolConstants.APPLICATION_VERSION, \"$version\");/" $filename > $filename.tmp
	mv $filename.tmp $filename
	echo -n ":"
done

echo " done.-"

cd a-k12-overwriter
mvn install -DperformRelease=true
cd ..


