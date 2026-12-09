package siniestros.handlers;

import org.apache.commons.mail.DefaultAuthenticator;
import org.apache.commons.mail.Email;
import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.SimpleEmail;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;

import siniestros.util.Config;
import siniestros.util.VariablesCamunda;
import siniestros.util.VariablesProceso;

public class EnviarCorreoHandler implements ExternalTaskHandler {
	
	private static final String HOST = "smtp.gmail.com";
	private final String REMITENTE = Config.get(MAIL_REMITENTE);
	private final String PASSWORD_APP = Config.get(MAIL_PASSWORD);
	private static final Integer PORT = 465;

	@Override
	public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {
		try {
			String plantilla = VariablesCamunda.getString(externalTask, VariablesProceso.PLANTILLA);
			String numeroPoliza = VariablesCamunda.getString(externalTask, VariablesProceso.NUMERO_POLIZA);
			String emailAsegurado = VariablesCamunda.getString(externalTask, VariablesProceso.EMAIL_ASEGURADO);
			String emailTaller = VariablesCamunda.getString(externalTask, VariablesProceso.EMAIL_TALLER);
			String emailContraria = VariablesCamunda.getString(externalTask, VariablesProceso.EMAIL_ASEGURADORA_CONTRARIA);

			String destinatario = emailAsegurado;
			String asunto = "Notificación de siniestro - Póliza " + numeroPoliza;
			String cuerpo = "Estimado cliente,\n\nLe informamos sobre el estado de su siniestro asociado a la póliza "
					+ numeroPoliza + ".";

			if (plantilla != null) {
				switch (plantilla) {
				case "RECHAZO_COBERTURA":
					asunto = "Siniestro rechazado por falta de cobertura - Póliza " + numeroPoliza;
					cuerpo = "Lamentamos informarle de que el siniestro comunicado no queda cubierto por las condiciones de su póliza "
							+ numeroPoliza + ".";
					break;
				case "SOLICITUD_DOCUMENTACION":
					asunto = "Documentación pendiente - Póliza " + numeroPoliza;
					cuerpo = "Para continuar con la tramitación de su siniestro (" + numeroPoliza
							+ "), necesitamos que nos envíe la documentación adicional pendiente.";
					break;
				case "ARCHIVO_SIN_DOCUMENTACION":
					asunto = "Expediente archivado - Póliza " + numeroPoliza;
					cuerpo = "Al no haber recibido la documentación solicitada en plazo, procedemos a archivar el expediente de su póliza "
							+ numeroPoliza + ".";
					break;
				case "DENEGACION_FRAUDE":
					asunto = "Resolución de siniestro - Póliza " + numeroPoliza;
					cuerpo = "Tras la revisión del departamento correspondiente, su reclamación sobre la póliza "
							+ numeroPoliza + " ha sido denegada, al haberse detectado un fraude.";
					break;
				case "AUTORIZACION_TALLER":
					destinatario = emailTaller;
					String matricula = VariablesCamunda.getString(externalTask, VariablesProceso.MATRICULA);
					asunto = "Autorización de reparación - Matrícula " + matricula;
					cuerpo = "Queda autorizada la reparación del vehículo con matrícula " + matricula + " (Póliza "
							+ numeroPoliza + ").";
					break;
				case "PROPUESTA":
					Double propuesta = VariablesCamunda.getDouble(externalTask, "importePropuesta");
					asunto = "Propuesta de indemnización - Póliza " + numeroPoliza;
					cuerpo = "Le remitimos nuestra propuesta de indemnización por importe de " + propuesta
							+ " € para la póliza " + numeroPoliza
							+ ".\nPor favor, respóndanos indicando si acepta la propuesta.";
					break;
				case "PETICION_FACTURA":
					destinatario = emailTaller;
					asunto = "Solicitud de factura de reparación - Póliza " + numeroPoliza;
					cuerpo = "Por favor, remítanos la factura correspondiente a la reparación autorizada bajo la póliza "
							+ numeroPoliza + ".";
					break;
				case "RECLAMACION_TERCERO":
					destinatario = emailContraria;
					String textoReclamacion = VariablesCamunda.getString(externalTask,
							VariablesProceso.TEXTO_RECLAMACION);
					asunto = "Reclamación de daños - Póliza " + numeroPoliza;
					cuerpo = (textoReclamacion != null) ? textoReclamacion
							: "Reclamación de responsabilidad civil por siniestro.";
					break;
				case "EXITO":
					asunto = "Siniestro cerrado - Póliza " + numeroPoliza;
					cuerpo = "Le confirmamos que su siniestro asociado a la póliza " + numeroPoliza
							+ " ha sido resuelto y cerrado satisfactoriamente.";
					break;
				}
			}

			if (destinatario != null && !destinatario.isBlank()) {
				enviarEmailGmail(destinatario, asunto, cuerpo);
				System.out
						.println("=== CORREO REAL ENVIADO A: " + destinatario + " | Plantilla: " + plantilla + " ===");
			} else {
				System.out.println("=== AVISO: Destinatario vacío para plantilla " + plantilla + " ===");
			}

			externalTaskService.complete(externalTask);

		} catch (Exception e) {
			externalTaskService.handleFailure(externalTask, "Error enviando correo por Gmail", e.getMessage(), 3, 5000);
		}
	}

	private void enviarEmailGmail(String destinatario, String asunto, String cuerpo) throws EmailException {
		Email email = new SimpleEmail();
		email.setHostName(HOST);
		email.setSmtpPort(PORT);
		email.setAuthenticator(new DefaultAuthenticator(REMITENTE, PASSWORD_APP));
		email.setSSLOnConnect(true);
		email.setFrom(REMITENTE);
		email.setSubject(asunto);
		email.setMsg(cuerpo);
		email.addTo(destinatario);
		email.send();
	}
}