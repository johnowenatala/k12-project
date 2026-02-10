package cl.k12.core.model;

public abstract class Type {
	
	private int id;
    private String name;
	private short version;
	private String humanName;
	private String iconPath;

	protected Type() {
		this(null,(short)0,null,null);
	}
	protected Type(String name, short version) {
		this(name,version,null,null);
	}
	protected Type(String name, short version, String humanName, String iconPath) {
		this.name = name;
		this.version = version;
		this.humanName = humanName;
		this.iconPath = iconPath;
	}
	
	public int getId() {
		return id;
	}
	public final void setId(int id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public final void setName(String name) {
		this.name = name;
	}
	public short getVersion() {
		return version;
	}
	public final void setVersion(short version) {
		this.version = version;
	}
	public String getHumanName() {
		return humanName;
	}
	public String getIconPath() {
		return iconPath;
	}
	
	@Override
	public final boolean equals(Object obj) {
		if (obj == this) {
			return true;
		}
		if (obj == null || !(obj instanceof Type)) {
			return false;
		}
		Type other = (Type) obj;
		return (getName() == null ? other.getName() == null : getName().equals(other.getName()))
			&& (getVersion() == other.getVersion())
			&& getClass().equals(other.getClass());
	}
	@Override
	public final int hashCode() {
		return (getName()+""+getVersion()).hashCode();
	}
	@Override
	public String toString() {
		return getClass().getSimpleName()+" "+getName()+" ("+getHumanName()+") v"+getVersion();
	}
}

