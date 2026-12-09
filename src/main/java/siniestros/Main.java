package siniestros;

import org.camunda.bpm.client.ExternalTaskClient;

import siniestros.config.ExternalTaskClientConfig;
import siniestros.handlers.ActualizarEstadoFinalHandler;
import siniestros.handlers.ArchivarExpedienteHandler;
import siniestros.handlers.AsignarPeritoHandler;
import siniestros.handlers.CalcularPropuestaHandler;
import siniestros.handlers.EnviarCorreoHandler;
import siniestros.handlers.IndemnizarAseguradoHandler;
import siniestros.handlers.PagarFacturaHandler;
import siniestros.handlers.PerdidaTotalHandler;
import siniestros.handlers.ProcesarPeritacionHandler;
import siniestros.handlers.RegistrarSiniestroHandler;
import siniestros.handlers.VerificarCoberturaHandler;

public class Main {

	public static void main(String[] args) {
		ExternalTaskClient client = ExternalTaskClientConfig.createClient();

		client.subscribe("registrar-siniestro")
			.handler(new RegistrarSiniestroHandler())
			.open();

		client.subscribe("verificar-cobertura")
			.handler(new VerificarCoberturaHandler())
			.open();
		
		client.subscribe("asignar-perito")
			.handler(new AsignarPeritoHandler())
			.open();
		
		client.subscribe("calcular-propuesta")
			.handler(new CalcularPropuestaHandler())
			.open();
		
		client.subscribe("perdida-total")
			.handler(new PerdidaTotalHandler())
			.open();
		
		client.subscribe("indemnizar-asegurado")
			.handler(new IndemnizarAseguradoHandler())
			.open();
		
		client.subscribe("pagar-factura")
			.handler(new PagarFacturaHandler())
			.open();
		
		client.subscribe("archivar-expediente")
			.handler(new ArchivarExpedienteHandler())
			.open();
		
		client.subscribe("enviar-correo")
			.handler(new EnviarCorreoHandler())
			.open();
		
		client.subscribe("procesar-peritacion")
			.handler(new ProcesarPeritacionHandler())
			.open();
		
		client.subscribe("actualizar-estado-final")
			.handler(new ActualizarEstadoFinalHandler())
			.open();
		
		System.out.println("Camunda iniciado de forma correcta");
	}

}
