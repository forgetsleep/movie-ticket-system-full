#!/bin/bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18
cd /Users/julian/movie-ticket-system-full/backend
mvn clean compile spring-boot:run
