module cl.duoc.concesionaria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.concesionaria to javafx.fxml;
    exports cl.duoc.concesionaria;
}