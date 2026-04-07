module com.interview_prep_mm {
    requires javafx.controls;
    requires javafx.fxml;
    requires json.simple;
    requires com.google.gson;
    requires junit;

    opens com.interview_prep_mm.controllers to javafx.fxml;
    opens com.interview_prep_mm to javafx.fxml;
    exports com.interview_prep_mm;
}
