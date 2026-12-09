package org.zkoss.reference.developer.uicomposing;

import org.zkoss.idom.Attribute;
import org.zkoss.zk.ui.metainfo.ComponentInfo;
import org.zkoss.zk.ui.metainfo.NamespaceParser;
import org.zkoss.zk.ui.metainfo.PageDefinition;

/**
 * Ignores attributes in the namespaces {@code urn:example:meta} (IDE-only metadata)
 * and {@code http://www.w3.org/XML/1998/namespace} (the xml: prefix), so they
 * never become component properties.
 */
public class IgnoreForeignNamespaceParser implements NamespaceParser {
	@Override
	public boolean isMatched(String nsURI) {
		return "urn:example:meta".equals(nsURI)
				|| "http://www.w3.org/XML/1998/namespace".equals(nsURI);
	}

	@Override
	public boolean parse(Attribute attr, ComponentInfo compInfo, PageDefinition pgdef) throws Exception {
		return true; // handled: the attribute is ignored
	}

	@Override
	public int getPriority() {
		return 0;
	}
}
