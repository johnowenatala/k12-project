#!/bin/bash
#
# startup script for a java service
#
#

set -e

# ## configuraciones base ###

NAME="nombre de la aplicacion"
# directorio base de la app
APP_HOME=.

# direccion absoluta jar principal del servicio
JAR_FILE="$APP_HOME/mig27.jar"
# clase con el main
MAIN_CLASS="cl.k12.migrations.Migration_27"
# lista de argumentos que recibe el programa (puede ser vacio)
APP_ARGS=""
# directorio donde estan las librerias. Se cargaran en el classpath *.jar de este directorio
LIB_DIR="$APP_HOME/mig27_lib"
# archivo donde se tirara el output. Si no se usara, se recomienda /dev/null
CONSOLE_LOG="$APP_HOME/mig27.log"


# ## parametros especificos para java, del estilo -Dalgo=valor ###
 
MEM_MAX="1024m"
PERM_SIZE_MAX="128M"

# Default Java options
# Set java.awt.headless=true if JAVA_OPTS is not set so the
# Xalan XSL transformer can work without X11 display on JDK 1.4+
# option to use My First Agent :D : -javaagent:$CATALINA_HOME/lib/MFAgent.jar
# JAVA_OPTS="-Djava.awt.headless=true -XX:MaxPermSize=128M -Xms128m -Xmx1184m -Dk12.instanceName=$INSTANCE_NAME"
JAVA_OPTS="-Djava.awt.headless=true -XX:MaxPermSize=$PERM_SIZE_MAX -Xmx$MEM_MAX"

# ## y ahora java ###

# Only support java 6 jvm
JAVA_HOME="/usr/lib/jvm/java-6-sun"

# ## ultimas cosas que se pueden cambiar ###

# Usuario con el cual se correra el script. Vacio para el usuario actual
S_USER=

# ## script. no debiera ser necesario modificar nada en adelante ###

REQUIRES_SUDO=false

if [ -n "$S_USER" ]; then
	REQUIRES_SUDO=true
fi

if $REQUIRES_SUDO ; then
	if [ `id -u` -ne 0 ]; then
		echo "You need root privileges to run this script"
		exit 1
	fi
fi

# Join main jar file with libs
JAR_FILES=$JAR_FILE
for JAR_LIB in $LIB_DIR/*.jar; do
	if [ -f $JAR_LIB ]; then
		JAR_FILES=$JAR_FILES:$JAR_LIB
	fi
done


if [ -n "$CONSOLE_LOG" -a ! -f "$CONSOLE_LOG" -a ! -d "$CONSOLE_LOG" ]; then
	# ensure the file exists
	if $REQUIRES_SUDO ; then
		sudo -u $S_USER touch $CONSOLE_LOG
	else
		touch $CONSOLE_LOG
	fi
fi

if [ ! -n "$CONSOLE_LOG" -o ! -f "$CONSOLE_LOG" ]; then
    echo "Location for saving console log invalid: $CONSOLE_LOG"
    echo "Ignoring it and using /dev/null"
    CONSOLE_LOG="/dev/null"
fi

CMD="$JAVA_HOME/bin/java -cp $JAR_FILES $JAVA_OPTS $MAIN_CLASS $APP_ARGS"

if [ -z "$JAVA_HOME" ]; then
	echo "no JDK found - please set JAVA_HOME"
	exit 1
fi
echo "Running $NAME:"
echo "$CMD" 
if $REQUIRES_SUDO ; then
	sudo -u $S_USER $CMD > $CONSOLE_LOG 2>&1
else
	$CMD > $CONSOLE_LOG 2>&1
fi
echo "Done"

exit 0
