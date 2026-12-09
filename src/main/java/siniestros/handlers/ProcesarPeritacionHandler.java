package siniestros.handlers;

import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;

import siniestros.util.VariablesCamunda;
import siniestros.util.VariablesProceso;

public class ProcesarPeritacionHandler implements ExternalTaskHandler {

	@Override
	public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {
		try {
			String vehiculoLocalizado = VariablesCamunda.getString(externalTask, VariablesProceso.VEHICULO_LOCALIZADO);
			String observaciones = VariablesCamunda.getString(externalTask, VariablesProceso.OBSERVACIONES_PERITAJE);

			if ("NO".equalsIgnoreCase(vehiculoLocalizado)) {
				System.out.println("=== VEHÍCULO NO LOCALIZABLE === Reprogramando peritación...\n");
				externalTaskService.handleBpmnError(externalTask, "VEHICULO_NO_LOCALIZABLE",
						"El vehículo no se encontraba en el taller/ubicación indicada");
				return;
			}

			System.out.println("=== PERITACIÓN PROCESADA === Observaciones: " + observaciones + "\n");
			externalTaskService.complete(externalTask);

		} catch (Exception e) {
			externalTaskService.handleFailure(externalTask, "Error procesando peritación", e.getMessage(), 3, 5000);
		}
	}

}
