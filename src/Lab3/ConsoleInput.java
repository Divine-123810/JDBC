package Lab3;

import java.util.List;
import java.util.Scanner;

public class ConsoleInput {
    private final Scanner scanner = new Scanner(System.in);

    public String readText(String prompt) {
        while(true){
            System.out.print(prompt);
            if(!scanner.hasNextLine()){
                throw new IllegalStateException("Input closed.");
            }
            String value = scanner.nextLine().trim();
            if(!value.isEmpty()){
                return value;
            }
            System.out.println("! This field cannot be empty.Try again.");

        }
    }

    public String readText(String prompt, int maxLength){
        while(true){
            String value = readText(prompt);
            if(value.length() <= maxLength){
                return value;
            }
            System.out.println("! Too long (max " + maxLength + "characters). Try again");
        }
    }

    public int readInt(String prompt, int min , int max){
        while(true){
            String value = readText(prompt);
            try{
                int number = Integer.parseInt(value);
                if(number >= min && number <= max){
                    return number;
                }
                System.out.println("! Enter a number between "+min+ " and "+max+ ".");
            }
            catch(NumberFormatException e){
                System.out.println("!'" + value + "'is not a whole number. Try again.");
            }
        }
    }

    public double readDouble(String prompt, double min, double max){
        while(true){
            String value = readText(prompt);
            try{
                double number = Double.parseDouble(value);
                if(Double.isFinite(number) && number >= min && number <= max){
                    return number;
                }
                System.out.println("! Enter a number between "+min+ " and "+max+ ".");
            }
            catch(NumberFormatException e){
                System.out.println("! '"+ value + "' is not a number. Try again");
            }
        }
    }

    public String readEmail(String prompt) {
        while (true){
            String value = readText(prompt ,100);
            if(value.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")){
                return value.toLowerCase();
            }
            System.out.println("! Invalid email format.");
        }
    }
    public String readOption(String prompt, List<String> options){
        while(true){
            String value = readText(prompt + " "+ options + ":");
            for(String option : options){
                if(option.equalsIgnoreCase(value)){
                    return option;
                }
            }
            System.out.println("! choose one of " + options + ".");
        }
    }

    public boolean confirm (String prompt){
        return readOption(prompt, List.of("yes", "No")).equals("Yes");
    }

}
