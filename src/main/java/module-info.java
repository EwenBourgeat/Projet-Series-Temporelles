module fr.serietemporelles {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.swing;
    requires org.json;

    // Synthia et ses dependances (modules automatiques)
    requires synthia.core;
    requires petitpoucet.core;
    requires petitpoucet.functions;

    opens fr.serietemporelles.interface_graphique to javafx.fxml;
    exports fr.serietemporelles.interface_graphique;
    exports fr.serietemporelles.pickers.base;
    exports fr.serietemporelles.pickers.evenements;
    exports fr.serietemporelles.pickers.combinaison;
    exports fr.serietemporelles.description;
    exports fr.serietemporelles.export;
    exports fr.serietemporelles.analyse;
}
