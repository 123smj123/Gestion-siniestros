package siniestros.handlers;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;

import siniestros.util.VariablesCamunda;
import siniestros.util.VariablesProceso;

public class CalcularPropuestaHandler implements ExternalTaskHandler {

	@Override
	public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {
		try {
			String danosMateriales = VariablesCamunda.getString(externalTask, VariablesProceso.DANOS_MATERIALES);
			String danosPersonales = VariablesCamunda.getString(externalTask, VariablesProceso.DANOS_PERSONALES);
			Double totalLesiones = VariablesCamunda.getDouble(externalTask, VariablesProceso.TOTAL_LESIONES);
			Boolean reparable = VariablesCamunda.getBoolean(externalTask, VariablesProceso.REPARABLE);

			Double costeReparacion = VariablesCamunda.getDouble(externalTask, VariablesProceso.COSTE_REPARACION);
			Double indemnizacionPerdidaTotal = VariablesCamunda.getDouble(externalTask, "indemnizacionPerdidaTotal");

			double totalMateriales = 0.0;
			if ("SI".equalsIgnoreCase(danosMateriales)) {
				if (Boolean.TRUE.equals(reparable)) {
					totalMateriales = (costeReparacion != null) ? costeReparacion : 0.0;
				} else {
					totalMateriales = (indemnizacionPerdidaTotal != null) ? indemnizacionPerdidaTotal : 0.0;
				}
			}

			double totalPersonales = 0.0;
			if ("SI".equalsIgnoreCase(danosPersonales) && totalLesiones != null) {
				totalPersonales = totalLesiones;
			}

			double importePropuesta = totalMateriales + totalPersonales;

			Map<String, Object> variables = new HashMap<>();
			variables.put("importePropuesta", importePropuesta);

			System.out.println("=== PROPUESTA DE INDEMNIZACIÓN CALCULADA ===\n" + "Materiales: " + totalMateriales
					+ " € | Personales: " + totalPersonales + " €\n" + "Total Propuesta: " + importePropuesta + " €\n");

			externalTaskService.complete(externalTask, variables);

		} catch (Exception e) {
			externalTaskService.handleFailure(externalTask, "Error calculando propuesta de indemnización",
					e.getMessage(), 3, 5000);
		}
	}

}
