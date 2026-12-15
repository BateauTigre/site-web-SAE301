package iut.nantes.sae301.catalogue.exception;

import java.util.Map;

/**
 * Levée pendant une réservation quand au moins un jeu n'a pas assez d'exemplaires.
 * C'est une RuntimeException : Spring annule alors toute la transaction (ROLLBACK).
 */
public class StockInsuffisantException extends RuntimeException {

    /** Pour chaque jeu en défaut : la quantité encore disponible. */
    private final Map<Long, Integer> stocksDisponibles;

    public StockInsuffisantException(Map<Long, Integer> stocksDisponibles) {
        super("Stock insuffisant pour au moins un jeu du panier.");
        this.stocksDisponibles = stocksDisponibles;
    }

    public Map<Long, Integer> getStocksDisponibles() {
        return stocksDisponibles;
    }
}
