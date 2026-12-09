package siniestros.handlers;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;

import siniestros.util.VariablesCamunda;
import siniestros.util.VariablesProceso;

public class PerdidaTotalHandler implements ExternalTaskHandler {

	@Override
	public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {
		try {
			Double valorVehiculo = VariablesCamunda.getDouble(externalTask, VariablesProceso.VALOR_VEHICULO);
			double valorVenal = (valorVehiculo != null) ? valorVehiculo : 0.0;
			// Ejemplo: indemnización del 100% del valor venal
			double indemnizacionPerdidaTotal = valorVenal;

			Map<String, Object> variables = new HashMap<>();
			variables.put("indemnizacionPerdidaTotal", indemnizacionPerdidaTotal);
			variables.put("perdidaTotalDeclarada", true);

			System.out.println("=== PÉRDIDA TOTAL DECLARADA ===\n" + "Valor venal: " + valorVenal
					+ " € | Indemnización calculada: " + indemnizacionPerdidaTotal + " €\n");

			externalTaskService.complete(externalTask, variables);

		} catch (Exception e) {
			externalTaskService.handleFailure(externalTask, "Error calculando pérdida total", e.getMessage(), 3, 5000);
		}
	}

}
