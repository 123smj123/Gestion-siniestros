package siniestros.handlers;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;

import siniestros.util.VariablesCamunda;
import siniestros.util.VariablesProceso;

public class RegistrarSiniestroHandler implements ExternalTaskHandler {

	@Override
	public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {
		try {
			String numeroPoliza = VariablesCamunda.getString(externalTask, VariablesProceso.NUMERO_POLIZA);
			String matricula = VariablesCamunda.getString(externalTask, VariablesProceso.MATRICULA);
			String tipoSiniestro = VariablesCamunda.getString(externalTask, VariablesProceso.TIPO_SINIESTRO);
			String fechaSiniestro = VariablesCamunda.getString(externalTask, VariablesProceso.FECHA_SINIESTRO);
			String descripcion = VariablesCamunda.getString(externalTask, VariablesProceso.DESCRIPCION);
			Double importeEstimado = VariablesCamunda.getDouble(externalTask, VariablesProceso.IMPORTE_ESTIMADO);
			String emailAsegurado = VariablesCamunda.getString(externalTask, VariablesProceso.EMAIL_ASEGURADO);
			String emailTaller = VariablesCamunda.getString(externalTask, VariablesProceso.EMAIL_TALLER);
			
			if (numeroPoliza == null || matricula == null || tipoSiniestro == null || fechaSiniestro == null) {
				throw new IllegalArgumentException("Faltan datos obligatorios para la creación del siniestro");
			}
			
			System.out.println(
					"=== SINIESTRO REGISTRADO ===\n" +
					"Póliza: " + numeroPoliza + "\n" +
					"Matrícula: " + matricula + "\n" +
					"Tipo: " + tipoSiniestro + "\n" +
					"Fecha: " + fechaSiniestro + "\n" +
					"Descripción: " + descripcion + "\n" +
					"Importe Estimado: " + importeEstimado + "\n" +
					"Email Asegurado: " + emailAsegurado + "\n" +
					"Email Taller: " + emailTaller + "\n"
			);
			
			
			Map<String, Object> variables = new HashMap<>();
			
			variables.put("siniestroRegistrado", true);
			variables.put(VariablesProceso.PLAZO_FIN_DOCUMENTACION, "PT1M"); //Cambiar en producción, 7 días
			variables.put(VariablesProceso.PLAZO_RECORDATORIO, "PT1M"); //8 días
			variables.put(VariablesProceso.PLAZO_RESPUESTA, "PT1M"); //5 días
			
			externalTaskService.complete(
					externalTask,
					variables
			);			
		}catch(Exception e) {
			externalTaskService.handleFailure(
					externalTask,
					"Error registrando el siniestro",
					e.getMessage(),
					3,
					5000
			);
		}
	}
	
}
