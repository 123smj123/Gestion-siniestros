package siniestros.handlers;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;

import siniestros.util.VariablesCamunda;
import siniestros.util.VariablesProceso;

public class AsignarPeritoHandler implements ExternalTaskHandler {

	@Override
	public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {
		try {
			String matricula = VariablesCamunda.getString(externalTask, VariablesProceso.MATRICULA);
			String peritoAsignado = "perito1";

			Map<String, Object> variables = new HashMap<>();
			variables.put("perito", peritoAsignado);

			System.out.println("=== PERITO ASIGNADO === Matrícula: " + matricula + " -> " + peritoAsignado + "\n");

			externalTaskService.complete(externalTask, variables);

		} catch (Exception e) {
			externalTaskService.handleFailure(externalTask, "Error asignando perito", e.getMessage(), 3, 5000);
		}	
	}

}
