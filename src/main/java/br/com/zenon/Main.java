package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {
//        Transaction t1 = new Transaction(
//                1, TransactionType.PAYMENT, new BigDecimal("9839.64"),
//                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
//                new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
//                false, false
//        );
//
//        Transaction t2 = new Transaction(
//                743, TransactionType.CASH_OUT, new BigDecimal("850002.52"),
//                new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
//                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
//                true, false
//        );
//
//        IO.println(t1);
//        IO.println(t2);
//        IO.println("----------------------------------------------");
//
        var transactionIngestor = new TransactionIngestor();
        List<Transaction> transactions = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv", 1000);
//
//        transactions.stream().limit(10).forEach(IO::println);
//        IO.println(transactions.size());
//
//        IO.println("----------------------------------------------");
//
//        List<Transaction> transactionsBadData = transactionIngestor.read("data/paysim_with_bad_data.csv", 1000);
//
//        transactionsBadData.forEach(IO::println);
//        IO.println(transactionsBadData.size());

        var fraudAnalyzer = new FraudAnalyzer(transactions);
        IO.println("1. Total de Fraudes: " + fraudAnalyzer.countFrauds());
        IO.println("2. Top 3 Fraudes de Maior Valor: ");
        fraudAnalyzer.findHighestValueFraudsAmounts(3)
                .forEach(amount -> IO.println("%.2f".formatted(amount))) ;
        IO.println("3. Clientes Suspeitos: ");
        fraudAnalyzer.findTopSuspiciousClients(5).forEach(IO::println);
        IO.println("4. Prejuízo Total: " + fraudAnalyzer.calculateTotalFraudLoss());
        IO.println("5. Fraudes por Tipo: ");
        fraudAnalyzer.countFraudByType().forEach((type, count) ->
                IO.println("- %s: %d".formatted(type, count)));

        IO.println("----------------------------------------------");

        TransactionRepository transactionRepository;

        transactionRepository = new TransactionListRepository(transactions);
        String notFoundOriginName = "C12345";
        transactionRepository.findByOriginName(notFoundOriginName)
                .ifPresentOrElse(IO::println, () -> IO.println("transacao nao encontrada para o nome: " + notFoundOriginName));

        IO.println("----------------------------------------------");

        String existingOriginName = "C1868032458";
        long start = System.nanoTime();
        transactionRepository.findByOriginName(existingOriginName)
                .ifPresentOrElse(IO::println, () -> IO.println("transacao nao encontrada para o nome: " + existingOriginName));
        long end = System.nanoTime();
        IO.println("Tempo de busca List(ms): " + (end - start) / 1_000_000.0);

        IO.println("----------------------------------------------");

        transactionRepository = new TransactionMapRepository(transactions);

        start = System.nanoTime();
        transactionRepository.findByOriginName(existingOriginName)
                .ifPresentOrElse(IO::println, () -> IO.println("transacao nao encontrada para o nome: " + existingOriginName));
        end = System.nanoTime();
        IO.println("Tempo de busca Map(ms): " + (end - start) / 1_000_000.0);


    }
}