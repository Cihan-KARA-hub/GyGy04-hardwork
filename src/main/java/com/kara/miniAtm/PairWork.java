package com.kara.miniAtm;

import java.util.Scanner;

public class PairWork {


    public static void main(String[] args) {
        boolean login = AtmProcess.login();
        if (login) AtmProcess.showMainMenu();
        else {
            System.out.println("Giriş Yapamadınız");
        }
    }

}

class Print {
    public static void menu() {
        System.out.println("\n--- MENÜ ---");
        System.out.println("1- Para Yatır");
        System.out.println("2- Para Çek");
        System.out.println("3- Bakiye Görüntüle");
        System.out.println("4- Fatura Öde (Elektrik/Su/İnternet)");
        System.out.println("5- Özet Görüntüle");
        System.out.println("6- Çıkış");
        System.out.print("Seçiminizi yapın (1-6): ");
    }

    public static void invoiceTypes() {
        System.out.println("\nFatura Türleri:");
        System.out.println("1- Elektrik (%5 indirim)");
        System.out.println("2- Su (%3 indirim)");
        System.out.println("3- İnternet (%2 indirim)");
        System.out.print("Fatura türünü seçin (1-3): ");
    }
}

class AtmProcess {
    private static final String CORRECT_USERNAME = "user";
    private static final String CORRECT_PASSWORD = "1234";
    static Scanner scanner = new Scanner(System.in);
    private static double balance = 0.0;
    private static double totalDeposit = 0.0;
    private static double totalWithdraw = 0.0;
    private static int totalBillsPaidCount = 0;
    private static double totalBillsAmounts = 0.0;
    private static double totalCommission = 0.0;

    public static Double getBalance() {
        return balance;
    }
    public static boolean login() {
        int attempts = 0;
        final int MAX_ATTEMPTS = 3;

        while (attempts < MAX_ATTEMPTS) {
            System.out.print("Kullanıcı adı: ");
            String username = scanner.nextLine();

            System.out.print("Şifre: ");
            String password = scanner.nextLine();

            // Bu satırlar yanlış:
            if (CORRECT_USERNAME.equals(username) && CORRECT_PASSWORD.equals(password)) {
                return true;
            } else {
                attempts++;
                int remaining = MAX_ATTEMPTS - attempts;
                if (remaining > 0) {
                    System.out.println("Hatalı giriş! Kalan deneme hakkı: " + remaining + "\n");
                }
            }
        }
        return false;
    }

    static void showMainMenu() {
        AtmProcess atm = new AtmProcess();

        boolean continueRunning = true;

        while (continueRunning) {
            Print.menu();
            int choice = scanner.nextInt();
            switch (choice) {
                case 1:
                    System.out.print("Yatırılacak tutarı girin: ");
                    double depositAmount = scanner.nextDouble();
                    atm.deposit(depositAmount);
                    break;
                case 2:
                    System.out.println("5000 TL ve üzeri çekimlerde %2 komisyon uygulanacaktır.");
                    System.out.print("Çekilecek tutarı girin: ");
                    double withdrawAmount = scanner.nextDouble();
                    atm.withDraw(withdrawAmount);
                    break;
                case 3:
                    System.out.printf("Güncel bakiyeniz: %.2f TL\n", getBalance());
                    break;
                case 4:
                    Print.invoiceTypes();
                    int billType = scanner.nextInt();
                    if (billType > 3 || billType < 0) {
                        System.out.println("Hata : Lutfen gecerli bir fatura numarası giriniz !");
                        break;
                    }
                    System.out.print("Fatura tutarını girin: ");
                    double billAmount = scanner.nextDouble();
                    if (billAmount <= 0) {
                        System.out.println("Hata: Fatura tutarı sıfırdan büyük olmalıdır!");
                        break;
                    }
                    atm.payBill(billType, billAmount);

                    break;
                case 5:
                    atm.printSummary();
                    break;
                case 6:
                    System.out.println("ATM sisteminden çıkılıyor... İyi günler!");
                    continueRunning = false;
                    break;
                default:
                    System.out.println("Hata: Geçersiz seçim! Lütfen 1-6 arasında bir sayı girin.");

            }
        }


    }


    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Tutar sifir veya negatif olamaz.");

        } else {
            balance = balance + amount;
            totalDeposit += amount;
            System.out.println(amount + " TL eklendi.");
        }

    }

    public void withDraw(double amount) {
        double commission = amount >= 5000 ? amount * 0.02 : 0;
        totalCommission += commission;
        double temp = commission + amount;

        if (temp <= balance) {
            //para çekebilir .
            balance = balance - temp;
            totalWithdraw += amount;
            System.out.println("---Çekim işlemi tamamlandı--- \n" +
                    "Çekilen komisyonlu miktar  miktar : " + temp + " TL\n"
                    + " Çekilen Komisyon : " + commission + " TL\n"
                    + " Kalan tutar : " + balance + " TL");
        } else {
            System.out.println("Yetersiz Bakiye \n" +
                    "Çekilmek istenen tutar :" + amount + " TL\n"
                    + "komisyon ücreti :" + commission + "TL");

        }
    }

    public void payBill(int billType, double billAmount) {
        String billName = null;
        double discountRate = 1;

        switch (billType) {
            case 1:
                billName = "Elektrik";
                discountRate = 0.05; // %5 indirim
                break;
            case 2:
                billName = "Su";
                discountRate = 0.03; // %3 indirim
                break;
            case 3:
                billName = "İnternet";
                discountRate = 0.02; // %2 indirim
                break;
            default:
                System.out.println("Hata: Geçersiz fatura türü!");

        }

        double discount = billAmount * discountRate;
        double finalAmount = billAmount - discount;
        if (finalAmount > balance) {
            System.out.printf("Hata: Yetersiz bakiye! %s faturası (indirimli): %.2f TL, Mevcut bakiye: %.2f TL\n",
                    billName, finalAmount, balance);
            return;
        }

        totalBillsAmounts += finalAmount;
        balance -= finalAmount;
        totalBillsPaidCount++;

        System.out.printf("%s faturası ödendi!\n", billName);
        System.out.printf("Orijinal tutar: %.2f TL\n", billAmount);
        System.out.printf("İndirim (%%%.0f): %.2f TL\n", discountRate * 100, discount);
        System.out.printf("Ödenen tutar: %.2f TL\n", finalAmount);
        System.out.printf("Güncel bakiye: %.2f TL\n", balance);
    }

    public void printSummary() {
        System.out.println("\n--- OZET ---");
        System.out.printf("Bakiye: %.2f%n", balance);
        System.out.printf("Toplam yatirilan: %.2f%n", totalDeposit);
        System.out.printf("Toplam cekilen: %.2f%n", (totalWithdraw));
        System.out.printf("Odenen fatura adedi: %d%n", totalBillsPaidCount);
//        System.out.printf("Toplam fatura tutari (indirimli): %.2f%n", totalBillsPaidAmount);

        double net =  totalWithdraw + totalBillsAmounts + totalCommission;
        System.out.println("Net hareket : " + net);
    }
}