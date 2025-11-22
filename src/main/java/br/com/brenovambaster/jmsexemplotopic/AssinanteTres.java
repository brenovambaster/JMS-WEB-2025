package br.com.brenovambaster.jmsexemplotopic;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.TextMessage;

/**
 * Assinante que recebe apenas mensagens urgentes com prioridade alta (1)
 *
 * @author breno
 */
@MessageDriven(activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/ExemploTopic"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Topic"),
    @ActivationConfigProperty(propertyName = "messageSelector", propertyValue = "tipoNoticia = 'urgente' AND prioridade = 1")
})
public class AssinanteTres implements MessageListener {

    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof TextMessage) {
                String texto = ((TextMessage) message).getText();
                String tipo = message.getStringProperty("tipoNoticia");
                int prioridade = message.getIntProperty("prioridade");
                System.out.println(">>> ASSINANTE 03 (FILTRADO - Urgente/Alta) recebeu notícia "
                        + tipo + " com prioridade " + prioridade + ": " + texto);
            }
        } catch (JMSException e) {
            System.err.println("Erro no Assinante 03: " + e.getMessage());
        }
    }
}
