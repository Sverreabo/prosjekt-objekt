package prosjekt.ical;

import java.util.Comparator;
import java.util.List;

import prosjekt.ical.model.AbstractCalendar;

public class CalendarImpl extends AbstractCalendar<CalEvent> {

	private String metaData = "";

	private List<String> supportedSortTypes = List.of("Tidspunkt", "Alfabetisk");
	private String sortType;


	public CalendarImpl() {
		super(); // Egentlig unødvendig

		this.sortType = this.supportedSortTypes.get(0);
	}

	public void setMetaData(String metaData) {
		if (metaData == null) throw new IllegalArgumentException("metaData kan ikke være null");
		if (metaData.length() > 0 && metaData.charAt(metaData.length() - 1) != '\n') throw new IllegalArgumentException("metaData må slutte på newline");
		this.metaData = metaData;
	}

	public String getMetaData() {
		return this.metaData;
	}

	@Override
	public void sort() {
		if (this.sortType.equals("Alfabetisk")) {
			this.sort(new AlphabeticalEventComparator());
		} else if (this.sortType.equals("Tidspunkt")) {
			this.sort(Comparator.naturalOrder());
		} else {
			throw new UnsupportedOperationException("Uimplementert sortType!");
		}
	}

	public List<String> getSupportedSortTypes() {
		return List.copyOf(supportedSortTypes);
	}

	public String getSortType() {
		return this.sortType;
	}

	public void setSortType(String sortType) {
		if (sortType == null) throw new IllegalArgumentException("sortType kan ikke være null");
		if (!this.supportedSortTypes.contains(sortType)) throw new IllegalArgumentException("sortType ikke støttet");
		this.sortType = sortType;
	}

}
