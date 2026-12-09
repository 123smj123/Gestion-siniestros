package siniestros.handlers;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;

import siniestros.util.VariablesCamunda;
import siniestros.util.VariablesProceso;

public class IndemnizarAseguradoHandler implements ExternalTaskHandler {

	@Override
	public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {
		try {
			String emailAsegurado = VariablesCamunda.getString(externalTask, VariablesProceso.EMAIL_ASEGURADO);
			Double importePago = VariablesCamunda.getDouble(externalTask, VariablesProceso.IMPORTE_PAGO);

			Map<String, Object> variables = new HashMap<>();
			variables.put("aseguradoIndemnizado", true);

			System.out.println("=== INDEMNIZACIÓN ABONADA AL ASEGURADO ===\n" + "Beneficiario: " + emailAsegurado
					+ " | Importe: " + importePago + " €\n");

			externalTaskService.complete(externalTask, variables);

		} catch (Exception e) {
			externalTaskService.handleFailure(externalTask, "Error indemnizando al asegurado", e.getMessage(), 3, 5000);
		}
	}

}
