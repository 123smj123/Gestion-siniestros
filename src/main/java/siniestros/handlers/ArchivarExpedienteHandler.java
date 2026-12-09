package siniestros.handlers;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;

import siniestros.util.VariablesCamunda;
import siniestros.util.VariablesProceso;

public class ArchivarExpedienteHandler implements ExternalTaskHandler {

	@Override
	public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {
		try {
			String numeroPoliza = VariablesCamunda.getString(externalTask, VariablesProceso.NUMERO_POLIZA);
			String estadoFinal = VariablesCamunda.getString(externalTask, VariablesProceso.ESTADO_FINAL);

			Map<String, Object> variables = new HashMap<>();
			variables.put("expedienteArchivado", true);

			System.out.println("=== EXPEDIENTE ARCHIVADO ===\n" + "Póliza: " + numeroPoliza + " | Motivo/Estado: "
					+ estadoFinal + "\n");

			externalTaskService.complete(externalTask, variables);

		} catch (Exception e) {
			externalTaskService.handleFailure(externalTask, "Error archivando expediente", e.getMessage(), 3, 5000);
		}
	}

}
