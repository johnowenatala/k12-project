package cl.k12.core.extensions.folder.ipages;

import cl.k12.core.extensions.folder.entities.Folder;

public interface IFolderPage {

	public abstract void setFolder(Folder folder);

	public abstract String getName();

}