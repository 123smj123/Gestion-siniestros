package siniestros.handlers;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;

import siniestros.util.VariablesCamunda;
import siniestros.util.VariablesProceso;

public class PagarFacturaHandler implements ExternalTaskHandler {

	@Override
	public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {
		try {
			String emailTaller = VariablesCamunda.getString(externalTask, VariablesProceso.EMAIL_TALLER);
			Double importePago = VariablesCamunda.getDouble(externalTask, VariablesProceso.IMPORTE_PAGO);

			Map<String, Object> variables = new HashMap<>();
			variables.put("facturaPagada", true);

			System.out.println("=== FACTURA DEL TALLER PAGADA ===\n" + "Taller: " + emailTaller + " | Importe: "
					+ importePago + " €\n");

			externalTaskService.complete(externalTask, variables);

		} catch (Exception e) {
			externalTaskService.handleFailure(externalTask, "Error pagando factura al taller", e.getMessage(), 3, 5000);
		}
	}

}
