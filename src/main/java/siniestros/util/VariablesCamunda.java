package siniestros.util;

import org.camunda.bpm.client.task.ExternalTask;

public class VariablesCamunda {
	private VariablesCamunda() {
		
	}
	
	public static String getString(ExternalTask task, String variable) {
		return task.getVariable(variable);
	}
	
	public static Double getDouble(ExternalTask task, String variable) {
		Number value = task.getVariable(variable);
		
		return value != null ? value.doubleValue() : null;
	}
	
	public static Integer getInteger(ExternalTask task, String variable) {
		Number value = task.getVariable(variable);
		
		return value != null ? value.intValue() : null;
	}
	
	public static Boolean getBoolean(ExternalTask task, String variable) {
		return task.getVariable(variable);
	}
}
