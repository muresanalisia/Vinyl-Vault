package view;

import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.ListView;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Alert;
import javafx.scene.Scene;
import java.time.LocalDate;
import model.Date;
import model.ModelManager;
import model.Trade;

public class TradesViewController {
    @FXML
    private Scene scene;

    @FXML
    private ListView<Trade> allTradesList;

    @FXML
    private ListView<Trade> lentTradesList;

    @FXML
    private ListView<Trade> borrowedTradesList;

    @FXML
    private ListView<Trade> overdueTradesList;

    @FXML
    private ListView<Trade> historyList;

    @FXML
    private DatePicker returnDatePicker;

    @FXML
    private TabPane tradesTabs;

    private ViewHandler viewHandler;
    private ModelManager modelManager;

    public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager) {
        this.scene = scene;

        this.viewHandler = viewHandler;
        this.modelManager = modelManager;

        for (ListView<Trade> list : new ListView[] { allTradesList, lentTradesList, borrowedTradesList, overdueTradesList, historyList }) {
            list.setCellFactory(view -> new ListCell<Trade>() {
                @Override
                protected void updateItem(Trade trade, boolean empty) {
                    super.updateItem(trade, empty);
                    setText(empty || trade == null ? null : tradeLine(trade));
                }
            });
        }

        updateLists();
    }

    // Two lines: the record, then who it is with and the dates
    private String tradeLine(Trade trade) {
        String who = trade.isLent() ? "Lent to " : "Borrowed from ";
        String end = trade.isReturned()
                ? "returned " + formatDate(trade.getReturnDate())
                : "due " + formatDate(trade.getDateInterval().getDueDate());
        return trade.getRecord().getTitle() + " - " + trade.getRecord().getArtistsText()
                + "\n" + who + trade.getPerson().getName()
                + "   (from " + formatDate(trade.getDateInterval().getStartDate()) + ", " + end + ")";
    }

    // Writes the date as DD.MM.YYYY with leading zeros, so every date lines up.
    private String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return String.format("%02d.%02d.%d", date.getDay(), date.getMonth(), date.getYear());
    }

    private void updateLists() {
        allTradesList.getItems().setAll(Sorting.tradesByStart(modelManager.getAllTrades()));

        lentTradesList.getItems().setAll(Sorting.tradesByStart(modelManager.getActiveLentTrades()));

        borrowedTradesList.getItems().setAll(Sorting.tradesByStart(modelManager.getActiveBorrowedTrades()));

        overdueTradesList.getItems().setAll(Sorting.tradesByStart(modelManager.getOverdueTrades()));

        historyList.getItems().setAll(Sorting.tradesByStart(modelManager.getTradeHistory()));
    }

    @FXML
    private void returnRecord() {
        Trade selectedTrade = allTradesList.getSelectionModel().getSelectedItem();

        if (selectedTrade == null) {
            showMessage("Please select a trade first.");
            return;
        }

        if (selectedTrade.isReturned()) {
            showMessage("This record has already been returned.");
            return;
        }

        LocalDate selectedDate = returnDatePicker.getValue();

        if (selectedDate == null) {
            showMessage("Please select a return date.");
            return;
        }

        Date returnDate = new Date(selectedDate.getDayOfMonth(), selectedDate.getMonthValue(), selectedDate.getYear());

        modelManager.returnRecord(selectedTrade, returnDate);

        updateLists();
        returnDatePicker.setValue(null);
    }

    // Opens the edit form for the trade selected in the tab that is showing
    @FXML
    private void onEditTrade() {
        Tab tab = tradesTabs.getSelectionModel().getSelectedItem();
        @SuppressWarnings("unchecked")
        ListView<Trade> list = (ListView<Trade>) tab.getContent();
        Trade selectedTrade = list.getSelectionModel().getSelectedItem();

        if (selectedTrade == null) {
            showMessage("Please select a trade first.");
            return;
        }

        viewHandler.openEditTradeView(selectedTrade);
    }

    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Trades");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Reloads the lists, so trades changed elsewhere show up when the page opens.
    public void reset() {
        if (modelManager != null) {
            updateLists();
        }
    }

    @FXML
    private void onBack() {
        viewHandler.openView("home");
    }

    public Scene getScene() {
        return scene;
    }
}
