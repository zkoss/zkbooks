package org.zkoss.reference.developer.testing;

import org.zkoss.zk.ui.*;
import org.zkoss.zk.ui.impl.*;
import org.zkoss.zk.ui.metainfo.*;
import org.zkoss.zk.ui.sys.PageCtrl;

/**
 * Generate a UUID based on a component's ID first, if it has one. If not, fall back to {@link StaticIdGenerator}.
 * With this generator, specify an id on the components you need to locate during testing.<br/>
 * The UUID is the UUID of the enclosing ID space owner, a separator, and the component's ID, e.g. {@code mainWin_form_ok}.
 * Components in an included page are prefixed with the UUID of the {@code <include>} that owns the page.
 * To get the same UUIDs in every environment, also specify an id on the ID space owners (window, idspace, macro
 * components...) and the {@code <include>} components on the path to those components; otherwise their counter-based
 * UUIDs become part of the prefix.<br/>
 * If the generated UUID is already used on the desktop (e.g. a component with the same ID is created before the
 * previous one is detached), it falls back to {@link StaticIdGenerator} instead of returning the same UUID again,
 * because ZK keeps asking the generator until it gets an unused UUID and throws
 * "It took too much time to look for unique UUID" after 10000 attempts.<br/>
 * Benefit:<br/>
 * Unlike {@link StaticIdGenerator}, component creation order doesn't affect the UUID of components with an ID.<br/>
 * @author hawk
 */
public class ComponentIdFirstGenerator extends StaticIdGenerator {

	private static final String SEPARATOR = "_";

	@Override
	public String nextComponentUuid(Desktop desktop, Component comp,
                                    ComponentInfo compInfo) {
		String id = comp.getId();
		if (id.isEmpty()) {
			// the UUID is assigned when the component is attached, before its properties are applied
			id = getIdFromComponentInfo(comp, compInfo);
		}
		if (!id.isEmpty()) {
			String uuid = getScopePrefix(comp) + id;
			if (desktop.getComponentByUuidIfAny(uuid) == null) {
				return uuid;
			}
			// already used on this desktop: fall back, never return the same UUID again
		}
		return super.nextComponentUuid(desktop, comp, compInfo);
	}

	protected String getIdFromComponentInfo(Component comp, ComponentInfo compInfo) {
		if (compInfo != null && compInfo.getProperties() != null) {
			for (Property p : compInfo.getProperties()) {
				if ("id".equals(p.getName())) {
					Object value = p.getValue(comp);
					return value != null ? value.toString() : "";
				}
			}
		}
		return "";
	}

	/**
	 * Returns the UUID of the enclosing ID space owner followed by a separator, or an empty string for components
	 * in the ID space of the main page. The owner's UUID is unique on the desktop, and was itself generated
	 * the same way, so the prefix reflects the whole ID space path.
	 */
	protected String getScopePrefix(Component comp) {
		// an ID space owner is its own space owner, so start from its parent
		Component start = comp instanceof IdSpace ? comp.getParent() : comp;
		IdSpace owner = start != null ? start.getSpaceOwner() : comp.getPage();
		Component scope = null;
		if (owner instanceof Component) {
			scope = (Component) owner;
		} else if (owner instanceof Page) {
			scope = ((PageCtrl) owner).getOwner(); // the <include> that owns this page, null for the main page
		}
		return scope != null ? scope.getUuid() + SEPARATOR : "";
	}

	@Override
	public String nextPageUuid(Page page) {
		return super.nextPageUuid(page);
	}

	@Override
	public String nextDesktopId(Desktop desktop) {
		return super.nextDesktopId(desktop);
	}
}
