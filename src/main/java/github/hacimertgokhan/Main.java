package github.hacimertgokhan;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) {
        System.out.println("M1 Veritabanı Test Sistemi Başlatılıyor...");

        // Veritabanı dosyasının yolu. Kendi JDBC URL formatın.
        String dbUrl = "jdbc:m1:file:./m1_test.db";

        // BU KISIM ÇOK ÖNEMLİ!
        // Kendi M1Driver sınıfının tam paket yolunu buraya yazmalısın.
        // Projenin groupId'si "io.github.hacimertgokhan" olduğu için büyük ihtimalle budur:
        String driverClassName = "io.github.hacimertgokhan.m1.jdbc.M1Driver";

        Connection connection = null;
        Statement statement = null;

        try {
            // --- HATA ÇÖZÜMÜ: Sürücüyü manuel olarak yüklüyoruz ---
            // Bu satır, "No suitable driver found" hatasını çözer.
            System.out.println("JDBC Sürücüsü '" + driverClassName + "' manuel olarak yükleniyor...");
            Class.forName(driverClassName);
            System.out.println("Sürücü başarıyla yüklendi.");

            // Artık bağlantı kurabiliriz.
            connection = DriverManager.getConnection(dbUrl);
            statement = connection.createStatement();

            System.out.println("\nBağlantı başarılı: " + dbUrl);

            // 1. ADIM: TABLO OLUŞTURMA
            System.out.println("\n[ADIM 1] OYUNCULAR tablosu oluşturuluyor...");
            statement.executeUpdate("CREATE TABLE PLAYERS (ID, NAME, SCORE)");
            System.out.println("Tablo başarıyla oluşturuldu.");

            // Temizlik: Testin her seferinde aynı sonuçları vermesi için eski kayıtları silelim.
            statement.executeUpdate("DELETE FROM PLAYERS");
            System.out.println("Eski kayıtlar temizlendi.");

            // 2. ADIM: VERİ EKLEME (INSERT)
            System.out.println("\n[ADIM 2] Oyuncular ekleniyor...");
            statement.executeUpdate("INSERT INTO PLAYERS VALUES (1, 'Alice', 100)");
            statement.executeUpdate("INSERT INTO PLAYERS VALUES (2, 'Bob', 95)");
            statement.executeUpdate("INSERT INTO PLAYERS VALUES (3, 'Charlie', 110)");
            System.out.println("3 oyuncu başarıyla eklendi.");

            // 3. ADIM: VERİ OKUMA (SELECT)
            System.out.println("\n[ADIM 3] Tablodaki mevcut veriler okunuyor...");
            printAllPlayers(statement);

            // 4. ADIM: VERİ GÜNCELLEME (UPDATE)
            System.out.println("\n[ADIM 4] 'Bob' adlı oyuncunun skoru güncelleniyor...");
            int rowsAffected = statement.executeUpdate("UPDATE PLAYERS SET SCORE = 99 WHERE NAME = 'Bob'");
            System.out.println(rowsAffected + " satır güncellendi.");

            System.out.println("\n--- Güncelleme Sonrası Veriler ---");
            printAllPlayers(statement);

            // 5. ADIM: VERİ SİLME (DELETE)
            System.out.println("\n[ADIM 5] 'Alice' adlı oyuncu siliniyor...");
            rowsAffected = statement.executeUpdate("DELETE FROM PLAYERS WHERE ID = 1");
            System.out.println(rowsAffected + " satır silindi.");

            System.out.println("\n--- Silme İşlemi Sonrası Nihai Veriler ---");
            printAllPlayers(statement);

            System.out.println("\n>>> M1 VERİTABANI TESTİ BAŞARIYLA TAMAMLANDI! <<<");

        } catch (ClassNotFoundException e) {
            System.err.println("!!! KRİTİK HATA: M1 JDBC sürücü sınıfı bulunamadı !!!");
            System.err.println("Kontrol edilmesi gereken: '" + driverClassName + "' yolunun doğru olduğundan emin olun.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("!!! Veritabanı işlemi sırasında bir hata oluştu !!!");
            e.printStackTrace();
        } finally {
            // Kaynakları her zaman kapatmalıyız.
            try {
                if (statement != null) statement.close();
                if (connection != null) connection.close();
                System.out.println("\nBağlantı ve kaynaklar kapatıldı.");
            } catch (SQLException e) {
                System.err.println("Kaynaklar kapatılırken bir hata oluştu.");
                e.printStackTrace();
            }
        }
    }

    /**
     * PLAYERS tablosundaki tüm kayıtları konsola formatlı bir şekilde yazdıran yardımcı metot.
     */
    private static void printAllPlayers(Statement statement) throws SQLException {
        // try-with-resources ile ResultSet'in otomatik kapanmasını sağlıyoruz.
        try (ResultSet rs = statement.executeQuery("SELECT * FROM PLAYERS")) {
            System.out.println("--------------------------");
            System.out.printf("%-5s %-10s %s\n", "ID", "NAME", "SCORE");
            System.out.println("--------------------------");
            int rowCount = 0;
            while (rs.next()) {
                // Not: autoParseType sadece Integer ve String destekliyordu.
                int id = Integer.parseInt(rs.getString("ID"));
                String name = rs.getString("NAME");
                int score = Integer.parseInt(rs.getString("SCORE"));
                System.out.printf("%-5d %-10s %d\n", id, name, score);
                rowCount++;
            }
            if (rowCount == 0) {
                System.out.println("(Tabloda hiç kayıt yok)");
            }
            System.out.println("--------------------------");
        }
    }
}