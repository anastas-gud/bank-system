package com.example.bankcards.bank.util;
import java.util.Random;

public class CardUtils {
    private static final Random random = new Random();

    public static String generateCardNumber() {
        // Генерируем 15 случайных цифр (без последней контрольной цифры)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 15; i++) {
            sb.append(random.nextInt(10));
        }

        // Вычисляем контрольную цифру по алгоритму Луна
        String partialNumber = sb.toString();
        int checkDigit = calculateLuhnCheckDigit(partialNumber);

        // Возвращаем полный номер карты (16 цифр)
        return partialNumber + checkDigit;
    }

    /**
     * Вычисляет контрольную цифру для номера карты по алгоритму Луна.
     * @param partialNumber Первые 15 цифр номера карты.
     * @return Контрольная цифра (0-9).
     */
    private static int calculateLuhnCheckDigit(String partialNumber) {
        int sum = 0;
        boolean alternate = false;

        // Обрабатываем цифры справа налево
        for (int i = partialNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(partialNumber.charAt(i));

            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1; // Складываем цифры двузначного числа
                }
            }

            sum += digit;
            alternate = !alternate;
        }

        return (10 - (sum % 10)) % 10;
    }
    public static boolean isValidLuhn(String cardNumber) {
        int sum = 0;
        boolean alternate = false;

        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));

            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }

            sum += digit;
            alternate = !alternate;
        }

        return (sum % 10) == 0;
    }
}