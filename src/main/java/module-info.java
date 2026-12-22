module Kyrsovaya {
    requires javafx.controls;
    requires javafx.fxml;

    opens ru.kafpin.translator to javafx.fxml;
    exports ru.kafpin.translator;
    opens ru.kafpin.translator.controller to javafx.fxml;
    requires org.slf4j;
    requires ch.qos.logback.classic;
    requires ch.qos.logback.core;
}