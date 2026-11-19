package org.zkoss.reference.component.data.tree;

import org.zkoss.reference.component.data.EmployeeService;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;
import org.zkoss.zul.Tree;

/**
 * Loads a large result when the page opens without holding up the page itself.
 * The page is sent with an empty tree in skeleton mode; the query runs in a
 * second request that the client sends back once it has rendered the page.
 */
public class SkeletonOnLoadComposer extends SelectorComposer<Component> {
    @Wire
    private Tree tree;
    private final EmployeeService service = new EmployeeService();

    @Override
    public void doAfterCompose(Component comp) throws Exception {
        super.doAfterCompose(comp);
        // Do not query here: the page would not reach the browser until the query returns.
        Events.echoEvent("onLoadData", tree, null);
    }

    @Listen("onLoadData = #tree")
    public void loadData() {
        tree.setModel(EmployeeTreeModels.byDepartment(service.findAll()));
        tree.setSkeleton(null);
    }
}
