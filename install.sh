#!/bin/bash
BASEDIR=`pwd`
for SUB in "k12-core" "k12-contactform" "k12-docrequest" "k12-document" "k12-file" "k12-formbox" "k12-news" "k12-photoalbum" "k12-quiz"; do
	cd "$BASEDIR/$SUB"
	echo "#################### INSTALLING $SUB ######################"
	mvn install -DperformRelease=true
done
