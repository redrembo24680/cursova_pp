module ua.lpnu.homeappliances {
    requires transitive javafx.controls;
    requires transitive javafx.graphics;
    requires javafx.fxml;
    requires org.apache.logging.log4j;
    requires org.apache.logging.log4j.core;
    requires org.xerial.sqlitejdbc;
    requires transitive java.sql;
    requires java.mail;

    opens ua.lpnu.homeappliances to javafx.fxml;
    opens ua.lpnu.homeappliances.ui to javafx.fxml;
    opens ua.lpnu.homeappliances.model to javafx.base;

    exports ua.lpnu.homeappliances;
    exports ua.lpnu.homeappliances.model;
    exports ua.lpnu.homeappliances.service;
    exports ua.lpnu.homeappliances.dao;
    exports ua.lpnu.homeappliances.ui;
    exports ua.lpnu.homeappliances.util;
}
