package br.com.brenovambaster.jmsexemplotopic;

import jakarta.annotation.Resource;
import jakarta.inject.Inject;
import jakarta.jms.JMSContext;
import jakarta.jms.Topic;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 *
 * @author breno
 */
@WebServlet(name = "ProdutorServlet", urlPatterns = {"/ProdutorServlet"})
public class ProdutorServlet extends HttpServlet {

    // Injeção do contexto JMS (Simplifica a criação de conexões e sessões)
    @Inject
    private JMSContext context;

    // Lookup do tópico que criamos no WildFly
    @Resource(lookup = "java:/topic/ExemploTopic")
    private Topic topic;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String mensagem = "Notícia Urgente: O sistema está funcionando! Hora: " + System.currentTimeMillis();

        try {
            // Envia a mensagem para o tópico
            context.createProducer().send(topic, mensagem);

            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<h1>Mensagem enviada para o Tópico!</h1>");
                out.println("<p>Conteúdo: " + mensagem + "</p>");
                out.println("<p>Verifique o log do servidor (Output) para ver os assinantes recebendo.</p>");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Erro ao enviar mensagem JMS: " + e.getMessage());
        }
    }

}
