package org.zkoss.reference.component.data.grid;

import org.zkoss.reference.component.data.EmployeeService;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;
import org.zkoss.zul.Button;
import org.zkoss.zul.Grid;
import org.zkoss.zul.ListModelList;

/**
 * Loads a large result after the user clicks a button. The click turns the
 * skeleton on and echoes an event; the query runs in that second request, so
 * the browser shows the placeholder while it waits.
 */
public class SkeletonOnEventComposer extends SelectorComposer<Component> {
    @Wire
    private Grid grid;
    @Wire
    private Button load;
    private final EmployeeService service = new EmployeeService();

    @Listen("onClick = #load")
    public void startLoading() {
        // Running the query here would send the skeleton and the data in one response,
        // so the placeholder would never be drawn.
        grid.setSkeleton("rect");
        load.setDisabled(true);
        Events.echoEvent("onLoadData", grid, null);
    }

    @Listen("onLoadData = #grid")
    public void loadData() {
        grid.setModel(new ListModelList<>(service.findAll()));
        grid.setSkeleton(null);
        load.setDisabled(false);
    }
}
