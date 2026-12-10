/*
 * Copyright 2009-2026 Contributors (see credits.txt)
 *
 * This file is part of jEveAssets.
 *
 * jEveAssets is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or (at your option) any later version.
 *
 * jEveAssets is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with jEveAssets; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 *
 */

package net.nikr.eve.jeveasset.gui.shared.filter;

import ca.odell.glazedlists.EventList;
import ca.odell.glazedlists.FilterList;
import ca.odell.glazedlists.SeparatorList;
import ca.odell.glazedlists.event.ListEvent;
import ca.odell.glazedlists.event.ListEventListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.Icon;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTable;
import net.nikr.eve.jeveasset.data.settings.Settings;
import net.nikr.eve.jeveasset.data.settings.SettingsUpdateListener;
import net.nikr.eve.jeveasset.gui.shared.filter.Filter.AllColumn;
import net.nikr.eve.jeveasset.gui.shared.filter.FilterMenu.SimpleFilter;
import net.nikr.eve.jeveasset.gui.shared.table.EnumTableColumn;
import net.nikr.eve.jeveasset.gui.shared.table.containers.NumberValue;
import net.nikr.eve.jeveasset.io.shared.DesktopUtil.HelpLink;


public abstract class FilterControl<E> implements ColumnCache<E>, SimpleFilterControl<E> {

	private final JFrame jFrame;
	private final String toolName;
	private final SimpleTableFormat<E> tableFormat;
	private final EventList<E> eventList;
	private final EventList<E> exportEventList;
	private final List<SettingsUpdateListener> settingsUpdateListenerList = new ArrayList<>();
	private final FilterList<E> filterList;
	private final Map<String, FilterSettings> filters;
	private final Map<String, List<Filter>> defaultFilters;
	private final FilterGui<E> gui;
	private final Map<E, String> cache;

	/** Do not use this constructor - it's here only for test purposes. */
	protected FilterControl() {
		jFrame = null;
		toolName = null;
		tableFormat = null;
		eventList = null;
		exportEventList = null;
		filterList = null;
		filters = null;
		defaultFilters = null;
		gui = null;
		cache = new HashMap<>();
	}

	protected FilterControl(final JFrame jFrame, final String toolName, SimpleTableFormat<E> tableFormat, final EventList<E> eventList, final EventList<E> exportEventList, final FilterList<E> filterList) {
		this.jFrame = jFrame;
		this.toolName = toolName;
		this.tableFormat = tableFormat;
		this.eventList = eventList;
		this.exportEventList = exportEventList;
		this.filterList = filterList;
		this.filters = Settings.get().getTableFilters(toolName);
		this.defaultFilters = Settings.get().getDefaultTableFilters(toolName);
		eventList.addListEventListener(new ListEventListener<E>() {
			@Override @SuppressWarnings("deprecation")
			public void listChanged(ListEvent<E> listChanges) {
				try {
					eventList.getReadWriteLock().readLock().lock();
					List<E> delete = new ArrayList<>();
					List<E> update = new ArrayList<>();
					while(listChanges.next()) {
						switch (listChanges.getType()) {
							case ListEvent.DELETE:
								addSafe(delete, listChanges.getOldValue());
								break;
							case ListEvent.UPDATE:
								addSafe(eventList, update, listChanges.getIndex());
								break;
						}
					}
					cacheDelete(delete);
					cacheUpdate(update);
				} finally {
					eventList.getReadWriteLock().readLock().unlock();
				}
			}
		});
		ListenerClass listener = new ListenerClass();
		filterList.addListEventListener(listener);
		gui = new FilterGui<>(jFrame, this, tableFormat);
		cache = new HashMap<>();
	}

	public abstract void loadFilter(FilterSettings filterSettings);

	public void clearCache() {
		cache.clear();
	}

	public void createCache() {
		cacheRebuild();
	}

	public void refilter() {
		gui.refilter();
	}

	public void repaint() {
		gui.repaint();
	}

	@Override
	public Map<E, String> getCache() {
		return cache;
	}

	@Override
	public void addCache(E e, String haystack) {
		cache.put(e, haystack);
	}

	private void cacheDelete(List<E> update) {
		if (update.isEmpty()) {
			return;
		}
		for (E e : update) {
			cache.remove(e); //Remove deleted cache
		}
	}

	private void cacheUpdate(List<E> update) {
		if (update.isEmpty()) {
			return;
		}
		for (E e : update) {
			cache.put(e, FilterMatcher.buildItemCache(tableFormat, e)); //Update outdated cache
		}
	}

	private void cacheRebuild() {
		cache.clear();
		try {
			getEventList().getReadWriteLock().readLock().lock();
			for (E e : getEventList()) {
				String s = FilterMatcher.buildItemCache(tableFormat, e);
				cache.put(e, s);
			}
		} finally {
			getEventList().getReadWriteLock().readLock().unlock();
		}
	}

	private void addSafe(final EventList<E> eventList, List<E> list, int index) {
		if (index >= 0 && index < eventList.size()) {
			list.add(eventList.get(index));
		}
	}

	private void addSafe(List<E> list, E e) {
		if (e != null) {
			list.add(e);
		}
	}

	public void updateColumns(boolean rebuildCache) {
		gui.updateColumns();
		if (rebuildCache) {
			cacheRebuild(); //Add or Remove column means everything have to be rebuild...
			refilter();
		}
	}

	public List<Filter> getCurrentFilters() {
		return gui.getFilters();
	}

	@Override
	public boolean isFiltersEmpty() {
		return gui.isFiltersEmpty();
	}

	public void clearCurrentFilters() {
		gui.clear();
	}

	public void addFilter(final Filter filter) {
		gui.addFilter(filter);
	}

	public void addFilters(final List<Filter> filters) {
		gui.addFilters(filters);
	}

	public String getCurrentFilterName() {
		return gui.getCurrentFilterName();
	}

	public JPanel getPanel() {
		return gui.getPanel();
	}

	public void addExportOption(final JMenuItem jMenuItem) {
		gui.addExportOption(jMenuItem);
	}

	public void setManualLink(final HelpLink helpLink, Icon icon) {
		gui.setManualLink(helpLink, icon);
	}

	public JMenu getMenu(final JTable jTable, final List<E> items) {
		boolean isNumeric = false;
		boolean isDate = false;
		SimpleFilter nonFilter = null;
		int columnIndex = jTable.getSelectedColumn();
		Set<SimpleFilter> simpleFilters = new HashSet<>();
		if (jTable.getSelectedColumnCount() == 1 //Single cell (column)
				//&& jTable.getSelectedRowCount() == 1 //Single cell (row)
				&& !items.isEmpty() //Single element
				&& !(items.get(0) instanceof SeparatorList.Separator) //Not Separator
				&& columnIndex >= 0 //Shown column
				&& columnIndex < tableFormat.getShownColumns().size()) { //Shown column
			EnumTableColumn<?> column = tableFormat.getShownColumns().get(columnIndex);
			nonFilter = new SimpleFilter(column, "");
			if (column != null) {
				isNumeric = isNumeric(column);
				isDate = isDate(column);
				for (E e : items) {
					String text = FilterMatcher.formatFilter(tableFormat.getColumnValue(e, column.name()));
					if (text != null) {
						simpleFilters.add(new SimpleFilter(column, text));
					}
				}
			}
		}
		return new FilterMenu<>(jFrame, gui, simpleFilters, nonFilter, isNumeric, isDate);
	}

	String getName() {
		return toolName;
	}

	public EventList<E> getEventList() {
		return eventList;
	}

	public EventList<E> getExportEventList() {
		return exportEventList;
	}

	public FilterList<E> getFilterList() {
		return filterList;
	}

	Map<String, FilterSettings> getFilters() {
		return filters;
	}

	@Override
	public Map<String, FilterSettings> getAllFilters() {
		//Need to be updated each time something has changed....
		Map<String, FilterSettings> allFilters = new HashMap<>();
		for (Map.Entry<String, List<Filter>> entry : defaultFilters.entrySet()) {
			allFilters.put(entry.getKey(), FilterSettings.get(entry.getValue()));
		}
		
		allFilters.putAll(filters);
		return allFilters;
	}

	Map<String, List<Filter>> getDefaultFilters() {
		return defaultFilters;
	}

	/**
	 * @return Current list of settings update listeners. List may be empty but should never be null.
	 */
	public List<SettingsUpdateListener> getSettingsUpdateListenerList() {
		return settingsUpdateListenerList;
	}

	/***
	 * @return Is the filter panel shown
	 */
	public boolean isFilterShown() {
		return gui.isFilterShown();
	}

	/***
	 * @param shown Whether to show the filter panel
	 */
	public void setFilterShown(boolean shown) {
		gui.setFilterShown(shown);
	}

	/**
	 * Overwrite to do stuff before filtering.
	 */
	protected void beforeFilter() { }

	/**
	 * Overwrite to do stuff after filtering.
	 */
	protected void afterFilter() { }

	/**
	 * Overwrite to do stuff after saved filters have been changed.
	 */
	protected void updateFilters() { }

	protected List<EnumTableColumn<E>> columnsAsList(final EnumTableColumn<E>[] fixme) {
		List<EnumTableColumn<E>> columns = new ArrayList<>();
		columns.addAll(Arrays.asList(fixme));
		return columns;
	}

	boolean isNumeric(final EnumTableColumn<?> column) {
		if (column == null) {
			return false;
		} else if (column instanceof AllColumn) {
			return false;
		} else if (Number.class.isAssignableFrom(column.getType())) {
			return true;
		} else if (NumberValue.class.isAssignableFrom(column.getType())) {
			return true;
		} else {
			return false;
		}
	}

	boolean isDate(final EnumTableColumn<?> column) {
		if (column == null) {
			return false;
		} else if (column instanceof AllColumn) {
			return false;
		} else if (Date.class.isAssignableFrom(column.getType())) {
			return true;
		} else {
			return false;
		}
	}

	boolean isAll(final EnumTableColumn<?> column) {
		return (column instanceof AllColumn);
	}


	private class ListenerClass implements ListEventListener<E> {
		@Override
		public void listChanged(final ListEvent<E> listChanges) {
			gui.updateShowing();
		}
	}
}
