//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package br.com.dio;

import br.com.dio.expcetion.AccountNotFoundException;
import br.com.dio.expcetion.NoFoundsEnoughException;
import br.com.dio.expcetion.PixInUseException;
import br.com.dio.model.AccountWallet;
import br.com.dio.model.Investment;
import br.com.dio.model.InvestmentWallet;
import br.com.dio.model.MoneyAudit;
import br.com.dio.repository.AccountRepository;
import br.com.dio.repository.InvestimentRepository;
import java.io.PrintStream;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

import static java.time.format.DateTimeFormatter.ISO_DATE_TIME;

public class Main {

    private final static AccountRepository accountRepository = new AccountRepository();
    private final static InvestimentRepository investmentRepository = new InvestimentRepository();

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Ola Bem-Vindos ao JF Bank");
        while (true){
            System.out.println("Selecione a operacao desejada ");
            System.out.println("1- Criar uma conta");
            System.out.println("2- Criar um investimento");
            System.out.println("3- Fazer um investimento");
            System.out.println("4- Depositar na conta");
            System.out.println("5- Sacar da conta");
            System.out.println("6- Transferencia entre Contas");
            System.out.println("7- Investir");
            System.out.println("8- Sacar Investimento");
            System.out.println("9- Listar contas");
            System.out.println("10-Listar Investimentos");
            System.out.println("11-Listar carteiras de investimentos");
            System.out.println("12-Atualizar investimentos");
            System.out.println("13-Historico de conta");
            System.out.println("14-Sair");
            var option = scanner.nextInt();
            switch (option){
                case 1->createAccount();
                case 2->createInvestment();
                case 3->createWalletInvestment();
                case 4->deposit();
                case 5->withdraw();
                case 6->transferToAccount();
                case 7->incInvestment();
                case 8->rescueInvestment();
                case 9->accountRepository.list().forEach(System.out::println);
                case 10->investmentRepository.list().forEach(System.out::println);
                case 11->investmentRepository.listWallets().forEach(System.out::println);
                case 12->{
                    investmentRepository.updateAmount();
                    System.out.println("Investimentos Reajustados");
                }
                case 13->checkHistory();

                case 14->System.exit(0);
                default-> System.out.println("Opção Invalida");

            }

        }

    }
    private static void createAccount(){
        System.out.println("Informe as chaves pix (separados por ';')");
        var pix = Arrays.stream(scanner.next().split(";")).toList();
        System.out.println("Informe o valor inicial de deposito");
        var amount = scanner.nextLong();
        try {
            var wallet = accountRepository.create(pix, amount);
            System.out.println("Conta Criada Com Sucesso: " + wallet);
        } catch (PixInUseException ex) {
            System.out.println("Erro ao criar conta: " + ex.getMessage());
        }
    }

    private static void createInvestment(){
        System.out.println("Informe a taxa do investimento");
        var tax = scanner.nextInt();
        System.out.println("Informe o valor inicial de deposito");
        var initialFunds = scanner.nextLong();
        var investment = investmentRepository.create(tax, initialFunds);
        System.out.println("Investimento criado"+ investment);
    }
    private static void withdraw(){
        System.out.println("Informe a Chave pix da conta para saque: ");
        var pix = scanner.next();
        System.out.println("Informe o valor que sera sacado: ");
        var amount = scanner.nextLong();
        try {
            accountRepository.withdraw(pix, amount);
        } catch(NoFoundsEnoughException | AccountNotFoundException ex){
            System.out.println(ex.getMessage());


        }
    }
    private static void deposit() {
        System.out.println("Informe a Chave pix da conta para deposito");
        var pix = scanner.next();
        System.out.println("Informe o valor que sera depositado: ");
        var amount = scanner.nextLong();
        try {
            accountRepository.deposit(pix, amount);
        }catch (AccountNotFoundException ex){
            System.out.println(ex.getMessage());
        }

    }
    private static void transferToAccount() {
        System.out.println("Informe a Chave pix da conta de Origem: ");
        var source = scanner.next();
        System.out.println("Informe a chave pix da conta de destino: ");
        var target = scanner.next();
        System.out.println("Informe o valor que sera depositado: ");
        var amount = scanner.nextLong();
        try {
            accountRepository.transferMoney(source, target, amount);
        }catch (AccountNotFoundException ex){
            System.out.println(ex.getMessage());
        }

    }
    private static void createWalletInvestment(){
        System.out.println("Informe a Chave pix da conta de Origem: ");
        var pix = scanner.next();
        var account = accountRepository.findByPix(pix);
        System.out.println("Informe o identificador do investimento");
        var investmentId = scanner.nextInt();
        var investmentWallet = investmentRepository.initInvestment(account, investmentId);
        System.out.println("Conta de investimento criada: " + investmentWallet );
    }
    private static void incInvestment() {
        System.out.println("Informe a Chave pix da conta para Investimento");
        var pix = scanner.next();
        System.out.println("Informe o valor que sera Investido: ");
        var amount = scanner.nextLong();
        try {
            investmentRepository.deposit(pix, amount);
        }catch (AccountNotFoundException ex){
            System.out.println(ex.getMessage());
        }
    }
    private static void rescueInvestment(){
        System.out.println("Informe a Chave pix da conta para o resgate do Investimento: ");
        var pix = scanner.next();
        System.out.println("Informe o valor que sera sacado: ");
        var amount = scanner.nextLong();
        try {
            investmentRepository.withdraw(pix, amount);
        } catch(NoFoundsEnoughException | AccountNotFoundException ex){
            System.out.println(ex.getMessage());


        }
    }
    private static void checkHistory(){
        System.out.println("Informe a Chave Pix da conta para verificar o extrato: ");
        var pix = scanner.next();
        AccountWallet wallet;
        try{
            var sortedHistory = accountRepository.getHistory(pix);
            sortedHistory.forEach((k,v)->{
                System.out.println(k.format(ISO_DATE_TIME));
                System.out.println(v.getFirst().transactionId());
                System.out.println(v.getFirst().description());
                System.out.println(v.size());
            });
        }catch (AccountNotFoundException ex){
            System.out.println(ex.getMessage());
        }


    }
}