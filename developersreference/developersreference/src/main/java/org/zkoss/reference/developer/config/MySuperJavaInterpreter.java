package org.zkoss.reference.developer.config;

import org.zkoss.zk.scripting.util.GenericInterpreter;

/** A minimal interpreter that only records the script it receives. */
public class MySuperJavaInterpreter extends GenericInterpreter {
	public static volatile String lastScript;

	@Override
	protected void exec(String script) {
		lastScript = script;
		System.out.println("[SuperJava] exec: " + script);
		set("superJavaResult", "handled by MySuperJavaInterpreter");
	}

	@Override
	public Object getNativeInterpreter() {
		return null;
	}
}
