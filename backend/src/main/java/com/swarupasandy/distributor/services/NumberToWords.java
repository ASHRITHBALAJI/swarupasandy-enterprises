package com.swarupasandy.distributor.services;

public class NumberToWords {

    private static final String[] units = {
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
        "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
    };

    private static final String[] tens = {
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    };

    public static String convert(double amount) {
        long rupees = (long) amount;
        long paise = Math.round((amount - rupees) * 100);

        String rupeesStr = convertRupees(rupees);
        String paiseStr = convertPaise(paise);

        if (rupeesStr.isEmpty() && paiseStr.isEmpty()) {
            return "Rupees Zero Only";
        }

        StringBuilder sb = new StringBuilder();
        if (!rupeesStr.isEmpty()) {
            sb.append("Rupees ").append(rupeesStr);
        }
        if (!paiseStr.isEmpty()) {
            if (!rupeesStr.isEmpty()) {
                sb.append(" and ");
            }
            sb.append(paiseStr).append(" Paise");
        }
        sb.append(" Only");
        return sb.toString();
    }

    private static String convertRupees(long number) {
        if (number == 0) {
            return "";
        }
        if (number < 0) {
            return "Minus " + convertRupees(-number);
        }

        StringBuilder sb = new StringBuilder();

        // Crores (1,00,00,000)
        if ((number / 10000000) > 0) {
            sb.append(convertRupees(number / 10000000)).append(" Crore ");
            number %= 10000000;
        }

        // Lakhs (1,00,000)
        if ((number / 100000) > 0) {
            sb.append(convertRupees(number / 100000)).append(" Lakh ");
            number %= 100000;
        }

        // Thousands (1,000)
        if ((number / 1000) > 0) {
            sb.append(convertRupees(number / 1000)).append(" Thousand ");
            number %= 1000;
        }

        // Hundreds (100)
        if ((number / 100) > 0) {
            sb.append(convertRupees(number / 100)).append(" Hundred ");
            number %= 100;
        }

        if (number > 0) {
            if (number < 20) {
                sb.append(units[(int) number]);
            } else {
                sb.append(tens[(int) (number / 10)]);
                if ((number % 10) > 0) {
                    sb.append(" ").append(units[(int) (number % 10)]);
                }
            }
        }

        return sb.toString().trim();
    }

    private static String convertPaise(long number) {
        if (number == 0) {
            return "";
        }
        if (number < 20) {
            return units[(int) number];
        }
        String res = tens[(int) (number / 10)];
        if ((number % 10) > 0) {
            res += " " + units[(int) (number % 10)];
        }
        return res;
    }
}
