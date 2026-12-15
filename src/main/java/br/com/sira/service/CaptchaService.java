package br.com.sira.service;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.security.SecureRandom;

@Service
public class CaptchaService {

    private record Desafio(String resposta, LocalDateTime expiracao) {}

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final ConcurrentHashMap<String, Desafio> desafios = new ConcurrentHashMap<>();

    public Map<String, String> gerar() {
        LocalDateTime agora = LocalDateTime.now();
        desafios.entrySet().removeIf(e -> !e.getValue().expiracao().isAfter(agora));

        StringBuilder codigo = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            codigo.append(CARACTERES.charAt(RANDOM.nextInt(CARACTERES.length())));
        }

        String id = UUID.randomUUID().toString();
        desafios.put(id, new Desafio(codigo.toString(), agora.plusMinutes(3)));

        return Map.of(
            "id", id,
            "imagem", gerarImagem(codigo.toString())
        );
    }

    private String gerarImagem(String codigo) {
        int largura = 250;
        int altura = 82;
        BufferedImage imagem = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagem.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(245, 247, 250));
        g.fillRect(0, 0, largura, altura);

        // Linhas de interferência no fundo.
        for (int i = 0; i < 7; i++) {
            g.setColor(new Color(100, 116, 139, 90));
            g.setStroke(new BasicStroke(1.2f));
            g.drawLine(RANDOM.nextInt(largura), RANDOM.nextInt(altura),
                       RANDOM.nextInt(largura), RANDOM.nextInt(altura));
        }

        Font fonte = new Font(Font.SANS_SERIF, Font.BOLD, 37);
        g.setFont(fonte);
        int espacamento = 8;
        int total = codigo.length() * 30 + (codigo.length() - 1) * espacamento;
        int x = (largura - total) / 2;

        for (int i = 0; i < codigo.length(); i++) {
            Graphics2D letra = (Graphics2D) g.create();
            letra.setFont(fonte);
            letra.setColor(new Color(25 + RANDOM.nextInt(45), 43 + RANDOM.nextInt(45), 65 + RANDOM.nextInt(55)));
            double angulo = Math.toRadians(RANDOM.nextInt(31) - 15);
            int y = 54 + RANDOM.nextInt(13) - 6;
            letra.rotate(angulo, x + 15, y - 15);
            letra.drawString(String.valueOf(codigo.charAt(i)), x, y);
            letra.dispose();
            x += 38;
        }

        // Pontos aleatórios para dificultar leitura automatizada simples.
        for (int i = 0; i < 55; i++) {
            g.setColor(new Color(80, 95, 115, 100));
            g.fillOval(RANDOM.nextInt(largura), RANDOM.nextInt(altura), 2, 2);
        }
        g.dispose();

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(imagem, "png", output);
            return Base64.getEncoder().encodeToString(output.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível gerar a imagem do CAPTCHA.", e);
        }
    }

    public void validar(String id, String resposta) {
        if (id == null || id.isBlank() || resposta == null || resposta.isBlank()) {
            throw new IllegalArgumentException("Digite os caracteres exibidos na imagem.");
        }

        Desafio desafio = desafios.remove(id);
        if (desafio == null || !desafio.expiracao().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Verificação expirada. Gere uma nova imagem.");
        }

        if (!desafio.resposta().equals(resposta.trim().toUpperCase())) {
            throw new IllegalArgumentException("CAPTCHA incorreto. Tente novamente.");
        }
    }
}
