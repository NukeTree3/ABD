module com.nuketree3.example.abd {
    requires javafx.controls;
    requires javafx.graphics;
    requires static lombok;
    requires java.management;
    requires org.apache.poi.ooxml;


    opens com.nuketree3.example.abd to javafx.fxml;
    exports com.nuketree3.example.abd.domain;
    opens com.nuketree3.example.abd.domain.cargo to javafx.fxml;
    exports com.nuketree3.example.abd.domain.cargo;
    opens com.nuketree3.example.abd.view to javafx.fxml;
    exports com.nuketree3.example.abd.view to javafx.graphics;
}