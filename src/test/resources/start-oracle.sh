#!/bin/sh
#jdbc:oracle:thin:@localhost:1521/FREEPDB1
docker run -d \
  --name oracle-23ai \
  -p 1521:1521 \
  -e ORACLE_PASSWORD=oracle123 \
  -e APP_USER=devuser \
  -e APP_USER_PASSWORD=devpass \
  -v oracle-data:/opt/oracle/oradata \
  gvenzl/oracle-free:latest
