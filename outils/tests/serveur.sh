#!/bin/bash
exec 3<>in
exec /usr/lib/jvm/java-21-openjdk-amd64/bin/java -Xmx3G -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dcom.mojang.eula.agree=true -jar paper.jar nogui <in
