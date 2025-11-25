package template;

import br.com.davidbuzatto.jsge.core.engine.EngineFrame;
import br.com.davidbuzatto.jsge.imgui.GuiButton;
import br.com.davidbuzatto.jsge.imgui.GuiInputDialog;
import br.com.davidbuzatto.jsge.math.Vector2;
import br.com.davidbuzatto.jsge.core.Camera2D;
import parser.Parser;
import parser.ast.*;
import parser.Token;

public class Main extends EngineFrame {

    private GuiButton btnGerarAST;
    private GuiInputDialog inputExpressao;
    private Camera2D camera;

    private Expressao raizAST;
    private double resultadoFinal;
    private Vector2 origem;

    private double offsetInicial = 250;

    public Main() {
        super(
                1000,
                600,
                "Parser JSGE",
                60,
                true,
                false,
                false,
                false,
                false,
                false
        );
    }

    @Override
    public void create() {

        origem = new Vector2(500, 100);
        camera = new Camera2D();

        btnGerarAST = new GuiButton(380, 30, 200, 40,
                "Gerar Árvore Sintática", this);
        tratarBotao(btnGerarAST);

        inputExpressao = new GuiInputDialog(
                "Entrada de Expressão",
                "Digite uma expressão aritmética:",
                true,
                this
        );
        tratarInputBox(inputExpressao);
    }

    @Override
    public void update(double delta) {

        btnGerarAST.update(delta);
        inputExpressao.update(delta);

        if (btnGerarAST.isMousePressed()) {
            inputExpressao.show();
        }

        if (inputExpressao.isCloseButtonPressed() || inputExpressao.isCancelButtonPressed()) {
            inputExpressao.hide();
        }

        if (inputExpressao.isOkButtonPressed() || inputExpressao.isEnterKeyPressed()) {
            String expr = inputExpressao.getValue().trim();
            if (!expr.isEmpty()) {
                try {

                    Parser parser = Parser.parse(expr);

                    
                    java.lang.reflect.Field fAst =
                            Parser.class.getDeclaredField("expressaoResultante");
                    fAst.setAccessible(true);
                    raizAST = (Expressao) fAst.get(parser);

                    
                    java.lang.reflect.Field fRes =
                            Parser.class.getDeclaredField("resultado");
                    fRes.setAccessible(true);
                    resultadoFinal = (double) fRes.get(parser);

                } catch (Exception e) {
                    System.out.println("Erro ao processar expressão: " + e.getMessage());
                    raizAST = null;
                    resultadoFinal = 0;
                }
            }
            inputExpressao.hide();
        }

        
        if (isKeyDown(KEY_KP_ADD) || isKeyDown(KEY_EQUAL)) {
            camera.zoom += 0.01;
        } else if (isKeyDown(KEY_KP_SUBTRACT) || isKeyDown(KEY_MINUS)) {
            camera.zoom -= 0.01;
            if (camera.zoom < 0.1) camera.zoom = 0.1;
        }

        
        if (isKeyDown(KEY_R)) {
            camera.zoom = 1;
            camera.offset = new Vector2(0, 0);
        }

        
        if (isKeyDown(KEY_UP)) camera.offset.y += 10;
        if (isKeyDown(KEY_DOWN)) camera.offset.y -= 10;
        if (isKeyDown(KEY_LEFT)) camera.offset.x += 10;
        if (isKeyDown(KEY_RIGHT)) camera.offset.x -= 10;
    }

    @Override
    public void draw() {

        clearBackground(WHITE);

        beginMode2D(camera);

        if (raizAST != null) {
            desenharAST(raizAST, origem.x, origem.y, offsetInicial);
        }

        endMode2D();

        btnGerarAST.draw();
        inputExpressao.draw();

        
        drawText("Resultado: " + resultadoFinal, 650, 25, BLACK);
        
        drawText("Caio Canalli e Thales Kirchner\nOrientação e Engine: Prof. Dr. David Buzatto", 10, 575, 10, BLACK);
    }

    private void desenharAST(Expressao e, double x, double y, double offset) {

        if (e == null) return;

        double raio = 25;

        fillCircle(new Vector2(x, y), raio, WHITE);
        drawCircle(new Vector2(x, y), raio, BLACK);

        String texto = obterRotulo(e);
        drawText(texto, x - texto.length() * 3, y - 5, BLACK);

        if (e instanceof ExpressaoBinaria bin) {

            Expressao esq = bin.getOperandoE();
            Expressao dir = bin.getOperandoD();

            if (esq != null) {

                double filhoX = x - offset;
                double filhoY = y + 100;

                double dx = filhoX - x;
                double dy = filhoY - y;
                double dist = Math.sqrt(dx * dx + dy * dy);

                double inicioX = x + (dx / dist) * raio;
                double inicioY = y + (dy / dist) * raio;
                double fimX = filhoX - (dx / dist) * raio;
                double fimY = filhoY - (dy / dist) * raio;

                drawLine(inicioX, inicioY, fimX, fimY, BLACK);

                desenharAST(esq, filhoX, filhoY, offset / 2);
            }

            if (dir != null) {

                double filhoX = x + offset;
                double filhoY = y + 100;

                double dx = filhoX - x;
                double dy = filhoY - y;
                double dist = Math.sqrt(dx * dx + dy * dy);

                double inicioX = x + (dx / dist) * raio;
                double inicioY = y + (dy / dist) * raio;
                double fimX = filhoX - (dx / dist) * raio;
                double fimY = filhoY - (dy / dist) * raio;

                drawLine(inicioX, inicioY, fimX, fimY, BLACK);

                desenharAST(dir, filhoX, filhoY, offset / 2);
            }
        }
    }

    private String obterRotulo(Expressao e) {
        if (e instanceof Numero n) return n.getToken().valor();
        if (e instanceof ExpressaoBinaria b) return b.getOperador().valor();
        return "?";
    }

    private void tratarBotao(GuiButton btn) {
        btn.setBackgroundColor(DARKGREEN);
        btn.setTextColor(BLACK);
        btn.setBorderColor(BLACK);
    }

    private void tratarInputBox(GuiInputDialog caixa) {
        caixa.setBorderColor(BLACK);
        caixa.setTitleBarBackgroundColor(DARKGREEN);
        caixa.setTitleBarTextColor(BLACK);
        caixa.setTextColor(BLACK);
    }

    public static void main(String[] args) {
        new Main();
    }
}