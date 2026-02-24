module com.interview_prep_mm {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.interview_prep_mm to javafx.fxml;
    exports com.interview_prep_mm;
}
