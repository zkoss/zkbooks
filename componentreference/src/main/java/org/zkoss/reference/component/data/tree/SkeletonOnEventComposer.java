package org.zkoss.reference.component.data.tree;

import org.zkoss.reference.component.data.EmployeeService;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;
import org.zkoss.zul.Button;
import org.zkoss.zul.Tree;

/**
 * Loads a large result after the user clicks a button. The click turns the
 * skeleton on and echoes an event; the query runs in that second request, so
 * the browser shows the placeholder while it waits.
 */
public class SkeletonOnEventComposer extends SelectorComposer<Component> {
    @Wire
    private Tree tree;
    @Wire
    private Button load;
    private final EmployeeService service = new EmployeeService();

    @Listen("onClick = #load")
    public void startLoading() {
        // Running the query here would send the skeleton and the data in one response,
        // so the placeholder would never be drawn.
        tree.setSkeleton("rect");
        load.setDisabled(true);
        Events.echoEvent("onLoadData", tree, null);
    }

    @Listen("onLoadData = #tree")
    public void loadData() {
        tree.setModel(EmployeeTreeModels.byDepartment(service.findAll()));
        tree.setSkeleton(null);
        load.setDisabled(false);
    }
}
