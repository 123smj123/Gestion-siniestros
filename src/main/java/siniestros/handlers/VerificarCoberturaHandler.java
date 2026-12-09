package siniestros.handlers;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;

import siniestros.util.VariablesCamunda;
import siniestros.util.VariablesProceso;

public class VerificarCoberturaHandler implements ExternalTaskHandler {

	@Override
	public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {
		try {
			String numeroPoliza = VariablesCamunda.getString(externalTask, VariablesProceso.NUMERO_POLIZA);
			String matricula = VariablesCamunda.getString(externalTask, VariablesProceso.MATRICULA);

			// Simulación de fallo técnico para activar el Boundary Error Event
			//POL-X999 -> Error con el sistema
			if (numeroPoliza != null && numeroPoliza.endsWith("999")) {
				System.out.println("=== ERROR DE SISTEMA AL VERIFICAR PÓLIZA " + numeroPoliza + " ===");
				externalTaskService.handleBpmnError(externalTask, "ERROR_SISTEMA",
						"Fallo de conexión con el sistema externo de pólizas");
				return;
			}

			// Simulación de datos de póliza según el número
			// POL-X000 -> No vigente
			// POL-X111 -> Seguro a terceros
			// POL-X222 -> Seguro a terceros ampliado
			// POL-XXXX -> Todo riesgo
			String vigente = (numeroPoliza != null && numeroPoliza.endsWith("000")) ? "NO" : "SI";
			String tipoCobertura = "TODO_RIESGO";
			if (numeroPoliza != null && numeroPoliza.endsWith("111")) {
				tipoCobertura = "TERCEROS";
			} else if (numeroPoliza != null && numeroPoliza.endsWith("222")) {
				tipoCobertura = "TERCEROS_AMPLIADO";
			}

			Map<String, Object> variables = new HashMap<>();
			variables.put(VariablesProceso.VIGENTE, vigente);
			variables.put(VariablesProceso.TIPO_COBERTURA, tipoCobertura);
			variables.put(VariablesProceso.DIAS_DESDE_ALTA_POLIZA, 180);
			variables.put(VariablesProceso.RECLAMACIONES_PREVIAS, 0);

			System.out.println("=== COBERTURA VERIFICADA ===\n" + "Póliza: " + numeroPoliza + " | Matrícula: "
					+ matricula + "\n" + "Vigente: " + vigente + " | Cobertura: " + tipoCobertura + "\n");

			externalTaskService.complete(externalTask, variables);

		} catch (Exception e) {
			externalTaskService.handleFailure(externalTask, "Error verificando cobertura", e.getMessage(), 3, 5000);
		}
	}

}
