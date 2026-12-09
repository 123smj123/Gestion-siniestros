package siniestros.handlers;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;

import siniestros.util.VariablesCamunda;
import siniestros.util.VariablesProceso;

public class ActualizarEstadoFinalHandler implements ExternalTaskHandler {

	@Override
	public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {
		try {
			String numeroPoliza = VariablesCamunda.getString(externalTask, VariablesProceso.NUMERO_POLIZA);
			String estadoFinal = VariablesCamunda.getString(externalTask, VariablesProceso.ESTADO_FINAL);

			// Si no viene informado como inputParameter, lo determinamos por el ID de la
			// tarea en el BPMN
			if (estadoFinal == null) {
				String activityId = externalTask.getActivityId();
				switch (activityId) {
				case "final_falta_cobertura":
					estadoFinal = "RECHAZADO_COBERTURA";
					break;
				case "final_falta_documentacion":
					estadoFinal = "ARCHIVADO_SIN_DOCUMENTACION";
					break;
				case "final_fraude":
					estadoFinal = "RECHAZADO_FRAUDE";
					break;
				case "final_caso_cerrado":
				default:
					estadoFinal = "CERRADO";
					break;
				}
			}

			Map<String, Object> variables = new HashMap<>();
			variables.put(VariablesProceso.ESTADO_FINAL, estadoFinal);

			System.out.println("=== PROCESO FINALIZADO ===\n" + "Póliza: " + numeroPoliza + " | Estado final: "
					+ estadoFinal + "\n");

			externalTaskService.complete(externalTask, variables);

		} catch (Exception e) {
			externalTaskService.handleFailure(externalTask, "Error actualizando estado final", e.getMessage(), 3, 5000);
		}
	}

}
