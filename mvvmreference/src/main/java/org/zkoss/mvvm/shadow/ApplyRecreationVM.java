package org.zkoss.mvvm.shadow;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.NotifyChange;

/**
 * Shows when &lt;apply&gt; re-creates its template under MVVM.
 * The refresh command notifies "item" without changing any value.
 */
public class ApplyRecreationVM {

	private final Item item = new Item("Notes", true);

	@Command
	@NotifyChange("item")
	public void refresh() {
		// nothing changes; the notification alone reloads every @load on vm.item.*
	}

	public Item getItem() {
		return item;
	}

	/** Evaluated by ${} when a template creates its components. */
	public String getNow() {
		return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
	}

	public static class Item {
		private final String title;
		private final boolean visible;

		public Item(String title, boolean visible) {
			this.title = title;
			this.visible = visible;
		}

		public String getTitle() {
			return title;
		}

		public boolean isVisible() {
			return visible;
		}
	}
}
