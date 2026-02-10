package cl.k12.core.extensions;

import java.util.EnumSet;

public enum ExtensionType {
	ResourceExtension(ResourceExtension.class,true),
	EmbeddedResourceExtension(EmbeddedResourceExtension.class,true),
	EmbeddedResourceAdapter(EmbeddedResourceAdapter.class,false),
	AccessControlExtension(AccessControlExtension.class,false),
	;
	
	public final Class<? extends Extension> interfaceClass;
	
	public final boolean siteFiltered;
	
	private ExtensionType(Class<? extends Extension> interfaceClass, boolean siteFiltered) {
		this.interfaceClass = interfaceClass;
		this.siteFiltered = siteFiltered;
	}
	
	public Class<? extends Extension> getInterface() {
		return interfaceClass;
	}
	
	public boolean isSiteFiltered() {
		return siteFiltered;
	}
	
	private static final ExtensionType[] siteFilteredTypes;
	private static final ExtensionType[] siteNonFilteredTypes;
	
	static {
		EnumSet<ExtensionType> filtered = EnumSet.noneOf(ExtensionType.class);
		for (ExtensionType extensionType : values()) {
			if (extensionType.siteFiltered) {
				filtered.add(extensionType);
			}
		}
		siteFilteredTypes = filtered.toArray(new ExtensionType[0]);
		siteNonFilteredTypes = EnumSet.complementOf(filtered).toArray(new ExtensionType[0]);
	}
	/**
	 * Entrega sólo los tipos de extensiones que se filtran por el sitio (o sólo los que no).
	 * @param siteFilteredTypes Si se entregan sólo los tipos que filtran por sitio o sólo los que no.
	 * @return Los tipos de extensiones elegidos
	 */
	public static ExtensionType[] values(boolean filteredOrNonFiltered) {
		return filteredOrNonFiltered ? siteFilteredTypes : siteNonFilteredTypes;
	}
	/**
	 * Entrega sólo los tipos de extensiones que se filtran por el sitio.
	 * @return Los tipos de extensiones que se filtran por el sitio
	 */
	public static ExtensionType[] siteFilteredValues() {
		return siteFilteredTypes;
	}
	/**
	 * Entrega sólo los tipos de extensiones que no se filtran por el sitio.
	 * @return Los tipos de extensiones que no se filtran por el sitio
	 */
	public static ExtensionType[] siteNonFilteredValues() {
		return siteNonFilteredTypes;
	}
	
}