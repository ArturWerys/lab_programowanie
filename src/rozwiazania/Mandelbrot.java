package rozwiazania;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Mandelbrot {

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

                Color color = new Color(intensity,intensity,intensity);

                image.setRGB(w, h, color.getRGB());

            }
        }
        return image;
    }

    public static void main(String[] args) throws IOException {
        BufferedImage image = generateImage(
                1024, 1024,
                -2.1, 0.6,
                -1.2, 1.2,
                200);

        File file = new File("mandelbrot.png");
        try {
            ImageIO.write(image, "png", file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
