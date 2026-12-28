import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.xml.soap.*;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class SOAPClient {

	private String endpoint;
	
	public SOAPClient(String endpoint) {
		this.endpoint = endpoint;
	}

	public void sendMessage(String message, String SOAPAction) throws IOException, SOAPException {
		// criar SOAPMessage
		InputStream is = new ByteArrayInputStream(message.getBytes());
		SOAPMessage request = MessageFactory.newInstance(SOAPConstants.SOAP_1_2_PROTOCOL).createMessage(null, is);
		MimeHeaders headers = request.getMimeHeaders();
		headers.addHeader("Content-Type", "application/soap+xml");
		headers.addHeader("Accept", "application/soap+xml");
		headers.addHeader("SOAPAction", SOAPAction);
		request.saveChanges();

		// criar SOAP Connection
		SOAPConnectionFactory soapConnectionFactory = SOAPConnectionFactory.newInstance();
        SOAPConnection soapConnection = soapConnectionFactory.createConnection();
        
        // fazer a chamada e imprimir a resposta
        SOAPMessage soapResponse = soapConnection.call(request, endpoint);
        if (soapResponse == null) {
            // resposta vazia (HTTP 200 ou 202): mensagem aceite
            return;
        }
        System.out.println("Response SOAP Message:");
        soapResponse.writeTo(System.out);
        System.out.println();
        checkResponse(soapResponse);
	}

	private void checkResponse(SOAPMessage response) throws SOAPException {
		SOAPBody body = response.getSOAPBody();
		if (body.hasFault()) {
			throw new SOAPException("SOAP Fault: " + body.getFault().getFaultString());
		}
		// ver messageRequestResponse em MessageRequestEntidade.wsdl
		NodeList responses = body.getElementsByTagNameNS("http://ama.gov.pt/services/xsd", "messageRequestResponse");
		if (responses.getLength() > 0) {
			NodeList results = ((Element) responses.item(0)).getElementsByTagNameNS("*", "result");
			String result = results.getLength() > 0 ? results.item(0).getTextContent().trim() : "";
			if (!result.equals("true") && !result.equals("1")) {
				throw new SOAPException("Mensagem recusada, result=" + result);
			}
		}
	}

}
