package br.com.brenovambaster.jmsexemplotopic;

import jakarta.annotation.Resource;
import jakarta.inject.Inject;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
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

    // Lookup do tópico que criamos no WildFly JNDI
    @Resource(lookup = "java:/topic/ExemploTopic")
    private Topic topic;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String tipoParam = request.getParameter("tipo");
        String prioridadeParam = request.getParameter("prioridade");

        // Define valores padrão se não fornecidos
        String tipo = (tipoParam != null && !tipoParam.isEmpty()) ? tipoParam : "normal";
        int prioridade = (prioridadeParam != null && !prioridadeParam.isEmpty())
                ? Integer.parseInt(prioridadeParam)
                : 2;

        String mensagem = "Notícia " + tipo + ": O sistema está funcionando! Hora: " + System.currentTimeMillis();

        try {
            // Cria a mensagem de texto
            TextMessage textMessage = context.createTextMessage(mensagem);

            // Adiciona propriedades para filtragem
            textMessage.setStringProperty("tipoNoticia", tipo);
            textMessage.setIntProperty("prioridade", prioridade);

            // Envia a mensagem para o tópico
            context.createProducer().send(topic, textMessage);

            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<h1>Mensagem enviada para o Tópico!</h1>");
                out.println("<p>Conteúdo: " + mensagem + "</p>");
                out.println("<p>Tipo: " + tipo + " | Prioridade: " + prioridade + "</p>");
                out.println("<p>Verifique o log do servidor (Output) para ver os assinantes recebendo.</p>");
                out.println("<hr>");
                out.println("<h3>Enviar outras mensagens:</h3>");
                out.println("<ul>");
                out.println(
                        "<li><a href='ProdutorServlet?tipo=urgente&prioridade=1'>Mensagem Urgente (Prioridade 1)</a></li>");
                out.println(
                        "<li><a href='ProdutorServlet?tipo=normal&prioridade=2'>Mensagem Normal (Prioridade 2)</a></li>");
                out.println(
                        "<li><a href='ProdutorServlet?tipo=critica&prioridade=1'>Mensagem Crítica (Prioridade 1)</a></li>");
                out.println(
                        "<li><a href='ProdutorServlet?tipo=informativa&prioridade=3'>Mensagem Informativa (Prioridade 3)</a></li>");
                out.println("</ul>");
            }
        } catch (JMSException e) {
            e.printStackTrace();
            response.sendError(500, "Erro ao enviar mensagem JMS: " + e.getMessage());
        }
    }

}
