package rozwiazania;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

public class Mandelbrot {

    // Domyślne parametry zbioru Mandelbrota
    private static final double MIN_REAL = -2.1;
    private static final double MAX_REAL = 0.6;
    private static final double MIN_IMAG = -1.2;
    private static final double MAX_IMAG = 1.2;
    private static final int MAX_ITERATIONS = 200;

    // Funkcja sprawdzająca po ilu iteracjach przekroczymy warunek |z| > 2
    public static int mandelbrotIterations(double cRel, double cImag, int maxIterations){

        int iterations = 0;

        // Warunki początkowe
        double x = 0;
        double y = 0;

        double z_rel = 0;
        double z_im = 0;

        while (iterations < maxIterations) {
            iterations += 1;

            z_rel = Math.pow(x,2) - Math.pow(y,2) + cRel;
            z_im = 2 * x * y + cImag;

            if (Math.pow(z_rel,2) + Math.pow(z_im,2) <= 4){
                x = z_rel;
                y = z_im;
            }
            else {
                break;
            }

        }
        return iterations;
    }

    // Funkcja do generacji obrazka
    public static BufferedImage generateImage(
            int width, int height,
            double minReal, double maxReal,
            double minImag, double maxImag,
            int maxIterations) {

       BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // Korzystając z ciągu arytmetycznego obliczam odległości między kolejnymi pikselami
        // (dla liczb zespolonych, bo one nie id&#x105; jak piksele 0,1,2,...)

        double stepReal = (maxReal - minReal) / (width-1);
        double stepImag = (maxImag - minImag) / (height-1);

        for(int h = 0; h < height; h++){

            for(int w = 0; w < width; w++){

                double cReal = minReal + w * stepReal;

                // Y obrazu schodzą do coraz niższych wartości
                double cImag = maxImag - h * stepImag;

                int iterations = mandelbrotIterations(cReal, cImag, maxIterations);

                double t = (double) iterations/maxIterations;

                int intensity = (int) (255 * (1-t));

                Color color;

                if (iterations == maxIterations) {
                    color = Color.BLACK;
                } else {
                    color = Color.getHSBColor(
                            (float) (0.61 + 9 * t),
                            0.55f,
                            0.75f);
                }

                image.setRGB(w, h, color.getRGB());

            }
        }
        return image;
    }

    public static double measureAverageTime(int size, int repetitions){

        long totalTime = 0;

        for(int i=0; i < repetitions; i++){
            long img_start_time = System.nanoTime();
            generateImage(size, size, MIN_REAL, MAX_REAL, MIN_IMAG, MAX_IMAG, MAX_ITERATIONS);
            long img_end_time = System.nanoTime();
            long time_img = img_end_time - img_start_time;
            totalTime += time_img;
        }

        return (double) totalTime / repetitions / 1e9;
    }

    public static void main(String[] args) throws IOException {

        // Przykładowy obraz
        BufferedImage image = generateImage(
                1024, 1024,
                MIN_REAL, MAX_REAL,
                MIN_IMAG, MAX_IMAG,
                MAX_ITERATIONS);

        ImageIO.write(image, "png", new File("mandelbrot.png"));

        // Test
        int[] sizes = {32, 64, 128, 256, 512, 1024, 2048, 4096, 8192};
        int repetitions = 20;

        // Kumpel Chat zaproponował rozgrzewkę Javy przed właściwymi pomiarami
        for (int i = 0; i < 20; i++) {

            generateImage(
                    512, 512,
                    MIN_REAL, MAX_REAL,
                    MIN_IMAG, MAX_IMAG,
                    MAX_ITERATIONS);
        }

        try (PrintWriter writer = new PrintWriter("eskperyment.csv")) {

            writer.println("size,pixels,average_time_s");
            for(int size:sizes){

                long pixels = (long) size * size;
                double averageTime = measureAverageTime(size,repetitions);

                // Wyświetlenie wyniku w konsoli
                System.out.println(
                        size + " x " + size + ": "
                                + averageTime + " s");

                writer.println(size + "," + pixels + "," + averageTime);
                writer.flush();

            }
        }

    }
}
