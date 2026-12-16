#!/bin/bash
javac -d out -cp ../../../lib/ojdbc17.jar */*.java
cd out
java -cp ".:../../../../lib/ojdbc17.jar" main.Main
cd ..