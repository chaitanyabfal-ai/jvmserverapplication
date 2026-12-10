FROM tomcat:10.1-jdk17-temurin

COPY config/tomcat/server.xml /usr/local/tomcat/conf/server.xml
COPY config/tomcat/tomcat-users.xml /usr/local/tomcat/conf/tomcat-users.xml
COPY config/tomcat/setenv.sh /usr/local/tomcat/bin/setenv.sh

RUN mkdir -p /var/log/middleware-app \
    && chmod +x /usr/local/tomcat/bin/setenv.sh \
    && rm -rf /usr/local/tomcat/webapps/*

COPY app/target/middleware-monitoring-app.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
