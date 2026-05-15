#!/bin/bash
mkdir -p out
javac -cp lib/mysql-connector-j-9.2.0.jar \
  src/util/JsonUtil.java \
  src/model/Category.java \
  src/model/Item.java \
  src/model/BillItem.java \
  src/model/Bill.java \
  src/DBManager.java \
  src/dao/CategoryDAO.java \
  src/dao/ItemDAO.java \
  src/dao/BillDAO.java \
  src/handler/StaticHandler.java \
  src/handler/CategoryHandler.java \
  src/handler/ItemHandler.java \
  src/handler/BillHandler.java \
  src/Main.java \
  -d out
echo "Compilation complete."
