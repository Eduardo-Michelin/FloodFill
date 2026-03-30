import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

class No<T> {
    T elemento;
    No<T> proximo;

    public No(T elemento) {
        this.elemento = elemento;
        this.proximo = null;
    }
}

class Ponto {
    int x, y;
    public Ponto(int x, int y) {
        this.x = x;
        this.y = y;
    }
}

class FilaEncadeada<T> {
    private No<T> primeiro;
    private No<T> ultimo;

    public void enqueue(T elemento) {
        No<T> novoNo = new No<>(elemento);
        if (primeiro == null) {
            primeiro = novoNo;
            ultimo = novoNo;
        } else {
            ultimo.proximo = novoNo;
            ultimo = novoNo;
        }
    }

    public T dequeue() {
        if (primeiro == null) return null;
        T elementoRemovido = primeiro.elemento;
        primeiro = primeiro.proximo;
        if (primeiro == null) {
            ultimo = null;
        }
        return elementoRemovido;
    }

    public boolean isEmpty() {
        return primeiro == null;
    }
}

public class FloodFill {

    static int contadorFrames = 0;

    public static void main(String[] args) {
        try {
            File arquivoEntrada = new File("floodfillteste.png");
            if (!arquivoEntrada.exists()) {
                System.out.println("Erro: A imagem não foi encontrada.");
                return;
            }
            BufferedImage imagem = ImageIO.read(arquivoEntrada);

            File diretorioFrames = new File("frames");
            if (!diretorioFrames.exists()) {
                diretorioFrames.mkdir();
            }

            int startX = 6;
            int startY = 5;

            int corDeFundo = imagem.getRGB(startX, startY);

            int controleMagenta = new Color(123, 45, 167).getRGB();

            if (corDeFundo == controleMagenta) {
                System.out.println("O pixel inicial já está na cor Magenta!");
                return;
            }

            System.out.println("Iniciando o Flood Fill...");

            executarFloodFill(imagem, startX, startY, corDeFundo, controleMagenta);

            File arquivoSaida = new File("resultado.png");
            ImageIO.write(imagem, "png", arquivoSaida);

            System.out.println("Processo concluído! Foram gerados " + contadorFrames + " quadros na pasta /frames.");

        } catch (IOException e) {
            System.out.println("Erro ao processar a imagem: " + e.getMessage());
        }
    }

    public static void executarFloodFill(BufferedImage img, int startX, int startY, int corAlvo, int controleMagenta) {
        int largura = img.getWidth();
        int altura = img.getHeight();

        FilaEncadeada<Ponto> filaPrimariaExecucao = new FilaEncadeada<>();

        filaPrimariaExecucao.enqueue(new Ponto(startX, startY));

        while (!filaPrimariaExecucao.isEmpty()) {
            Ponto pixelSentinela = filaPrimariaExecucao.dequeue();

            int px = pixelSentinela.x;
            int py = pixelSentinela.y;

            if (px < 0 || px >= largura || py < 0 || py >= altura) {
                continue;
            }

            if (img.getRGB(px, py) == corAlvo) {

                img.setRGB(px, py, controleMagenta);

                contadorFrames++;
                salvarFrame(img, contadorFrames);

                filaPrimariaExecucao.enqueue(new Ponto(px, py - 1));
                filaPrimariaExecucao.enqueue(new Ponto(px, py + 1));
                filaPrimariaExecucao.enqueue(new Ponto(px - 1, py));
                filaPrimariaExecucao.enqueue(new Ponto(px + 1, py));
            }
        }
    }

    private static void salvarFrame(BufferedImage img, int numeroFrame) {
        try {
            String nomeArquivo = String.format("frames/frame_%03d.png", numeroFrame);
            File arquivoFrame = new File(nomeArquivo);
            ImageIO.write(img, "png", arquivoFrame);
        } catch (IOException e) {
            System.out.println("Erro ao salvar frame: " + e.getMessage());
        }
    }
}