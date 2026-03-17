FROM eclipse-temurin:21-jre

WORKDIR /usrapp/bin

ENV PORT 4567

COPY target/classes /usrapp/bin/classes
COPY target/dependency /usrapp/bin/dependency

CMD ["java","-cp","./classes:./dependency/*","co.edu.escuelaing.sparkdockerdemolive.RestServiceApplication"]
