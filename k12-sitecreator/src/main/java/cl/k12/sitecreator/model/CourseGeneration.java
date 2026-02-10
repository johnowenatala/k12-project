/**
 * $Id: CourseGeneration.java 2862 2011-03-28 23:24:53Z john $
 */
package cl.k12.sitecreator.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * @author john
 *
 */
public class CourseGeneration implements Serializable {

	private static final long serialVersionUID = 3669038150053220204L;
	
	private TreeMap<String,GTeacher> teachers = new TreeMap<String, CourseGeneration.GTeacher>();

	private TreeMap<String,GLevel> levels = new TreeMap<String, CourseGeneration.GLevel>();
	
	public void add(String username, String levelName, String courseName) {
		add(username,null,null, levelName, courseName);
	}
	public void add(String username, String userFirstName, String userLastname, String levelName, String courseName) {
		GTeacher teacher;
		if (userFirstName == null || userLastname == null) {
			teacher = getT(username);
		} else {
			teacher = getT(username,userFirstName,userLastname);
		}
		GLevel level = getL(levelName);
		GCourse course = getC(level,courseName);
		
		teacher.courses.add(course);
		course.teachers.add(teacher.name);
	}
	
	public Set<String> getTeachers() {
		return teachers.keySet();
	}
	public String getTeacherFirstName(String teacher) {
		return teachers.get(teacher).firstName;
	}
	public String getTeacherLastName(String teacher) {
		return teachers.get(teacher).lastName;
	}
	
	public Set<String> getLevels() {
		return levels.keySet();
	}
	
	public Set<String> getCourses(String levelName) {
		GLevel level = levels.get(levelName);
		if (level == null) {
			return Collections.emptySet();
		}
		return level.courses.keySet();
	}
	public Set<String> getTeachers(String levelName, String courseName) {
		GLevel level = levels.get(levelName);
		if (level == null) {
			return Collections.emptySet();
		}
		GCourse course = level.courses.get(courseName);
		if (course == null) {
			return Collections.emptySet();
		}
		return course.teachers;
	}
	public List<String> listCourses(String username) {
		GTeacher teacher = teachers.get(username);
		if (teacher == null || teacher.courses.isEmpty()) {
			return Collections.emptyList();
		}
		List<String> list = new ArrayList<String>();
		for (GCourse course : teacher.courses) {
			list.add(course.name + " - " + course.level.name);
		}
		return list;
	}
	
	private GTeacher getT(String username, String firstName, String lastName) {
		GTeacher teacher = getT(username); 
		teacher.firstName = firstName;
		teacher.lastName = lastName;
		return teacher;
	}
	private GTeacher getT(String username) {
		GTeacher teacher = teachers.get(username); 
		if (teacher == null) {
			teacher = new GTeacher();
			teacher.name = username;
			teachers.put(username, teacher);
		}
		return teacher;
	}
	private GLevel getL(String levelName) {
		GLevel level = levels.get(levelName); 
		if (level == null) {
			level = new GLevel();
			level.name = levelName;
			levels.put(levelName, level);
		}
		return level;
	}
	private GCourse getC(GLevel level, String courseName) {
		GCourse course = level.courses.get(courseName);
		if (course == null) {
			course = new GCourse();
			course.name = courseName;
			course.level = level;
			level.courses.put(courseName,course);
		}
		return course;
	}
	

	public static class GTeacher implements Serializable, Comparable<GTeacher> {
		private static final long serialVersionUID = 1313757332661666916L;
		private ArrayList<GCourse> courses = new ArrayList<CourseGeneration.GCourse>();
		private String name;
		private String firstName;
		private String lastName;
		@Override
		public int compareTo(GTeacher o) {
			if (o == null) return 1;
			if (this == o || name == o.name) return 0;
			if (name == null) return -1;
			return name.compareTo(o.name);
		}

		@Override
		public boolean equals(Object obj) {
			return this == obj || (
					obj instanceof GTeacher && (
							name == ((GTeacher)obj).name || (
									name != null && name.equals(((GTeacher)obj).name)
							)
					)
			);
		}
	}

	public static final class GLevel implements Serializable, Comparable<GLevel>  {
		private static final long serialVersionUID = 3301390856005066078L;
		private TreeMap<String,GCourse> courses = new TreeMap<String,CourseGeneration.GCourse>();
		private String name;
		@Override
		public int compareTo(GLevel o) {
			if (o == null) return 1;
			if (this == o || name == o.name) return 0;
			if (name == null) return -1;
			return name.compareTo(o.name);
		}
		@Override
		public boolean equals(Object obj) {
			return this == obj || (
					obj instanceof GLevel && (
							name == ((GLevel)obj).name || (
									name != null && name.equals(((GLevel)obj).name)
							)
					)
			);
		}
	}
	
	public static class GCourse implements Serializable, Comparable<GCourse>  {
		private static final long serialVersionUID = 7125987490930421238L;
		private GLevel level;
		private TreeSet<String> teachers = new TreeSet<String>();
		private String name;
		@Override
		public int compareTo(GCourse o) {
			if (o == null) return 1;
			if (this == o || name == o.name) return 0;
			if (name == null) return -1;
			return name.compareTo(o.name);
		}
		@Override
		public boolean equals(Object obj) {
			return this == obj || (
					obj instanceof GCourse && (
							name == ((GCourse)obj).name || (
									name != null && name.equals(((GCourse)obj).name)
							)
					)
			);
		}
	}
}
