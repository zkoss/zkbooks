package org.zkoss.reference.developer.uicomposing;

import org.zkoss.idom.Attribute;
import org.zkoss.zk.ui.metainfo.ComponentInfo;
import org.zkoss.zk.ui.metainfo.NamespaceParser;
import org.zkoss.zk.ui.metainfo.PageDefinition;

/**
 * Handles attributes in the namespace {@code http://example.com/ns/upper}
 * by setting their value in upper case.
 */
public class UpperCaseNamespaceParser implements NamespaceParser {
	private static final String NAMESPACE_URI = "http://example.com/ns/upper";

	@Override
	public boolean isMatched(String nsURI) {
		return NAMESPACE_URI.equals(nsURI);
	}

	@Override
	public boolean parse(Attribute attr, ComponentInfo compInfo, PageDefinition pgdef) throws Exception {
		compInfo.addProperty(attr.getLocalName(), attr.getValue().toUpperCase(), null);
		return true;
	}

	@Override
	public int getPriority() {
		return 0;
	}
}
