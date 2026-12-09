module cl.duoc.concesionaria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.concesionaria to javafx.fxml;
    exports cl.duoc.concesionaria;
    exports cl.duoc.concesionaria.controller;
    opens cl.duoc.concesionaria.controller to javafx.fxml;
}