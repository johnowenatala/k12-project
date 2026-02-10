package cl.k12.core.model;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteOrder;

import javax.imageio.stream.FileImageOutputStream;
import javax.imageio.stream.IIOByteBuffer;
import javax.imageio.stream.ImageOutputStream;

public class K12FileImageOutputStream extends OutputStream implements
		ImageOutputStream {

	private FileImageOutputStream s;
	
	public K12FileImageOutputStream(File file) {
		try {
			s = new FileImageOutputStream(file);
		} catch (FileNotFoundException e) {
		} catch (IOException e) {
		}
	}
	
	@Override
	public void write(int b) throws IOException {
		s.write(b);
	}

	@Override
	public void flushBefore(long pos) throws IOException {
		s.flushBefore(pos);
	}

	@Override
	public void writeBit(int bit) throws IOException {
		s.writeBit(bit);
	}

	@Override
	public void writeBits(long bits, int numBits) throws IOException {
		s.writeBits(bits, numBits);
	}

	@Override
	public void writeBoolean(boolean v) throws IOException {
		s.writeBoolean(v);
	}

	@Override
	public void writeByte(int v) throws IOException {
		s.writeByte(v);
	}

	@Override
	public void writeBytes(String s) throws IOException {
		writeBytes(s);
	}

	@Override
	public void writeChar(int v) throws IOException {
		s.writeChar(v);
	}

	@Override
	public void writeChars(String s1) throws IOException {
		s.writeChars(s1);
	}

	@Override
	public void writeChars(char[] c, int off, int len) throws IOException {
		s.writeChars(c, off, len);
	}

	@Override
	public void writeDouble(double v) throws IOException {
		s.writeDouble(v);
	}

	@Override
	public void writeDoubles(double[] d, int off, int len) throws IOException {
		s.writeDoubles(d, off, len);
	}

	@Override
	public void writeFloat(float v) throws IOException {
		s.writeFloat(v);
	}

	@Override
	public void writeFloats(float[] f, int off, int len) throws IOException {
		s.writeFloats(f, off, len);
	}

	@Override
	public void writeInt(int v) throws IOException {
		s.writeInt(v);
	}

	@Override
	public void writeInts(int[] i, int off, int len) throws IOException {
		s.writeInts(i, off, len);
	}

	@Override
	public void writeLong(long v) throws IOException {
		s.writeLong(v);
	}

	@Override
	public void writeLongs(long[] l, int off, int len) throws IOException {
		s.writeLongs(l, off, len);
	}

	@Override
	public void writeShort(int v) throws IOException {
		s.writeShort(v);
	}

	@Override
	public void writeShorts(short[] s1, int off, int len) throws IOException {
		s.writeShorts(s1, off, len);
	}

	@Override
	public void writeUTF(String s1) throws IOException {
		s.writeUTF(s1);
	}

	@Override
	public int getBitOffset() throws IOException {
		return s.getBitOffset();
	}

	@Override
	public ByteOrder getByteOrder() {
		return s.getByteOrder();
	}

	@Override
	public long getFlushedPosition() {
		return s.getFlushedPosition();
	}

	@Override
	public long getStreamPosition() throws IOException {
		return s.getStreamPosition();
	}

	@Override
	public boolean isCached() {
		return s.isCached();
	}

	@Override
	public boolean isCachedFile() {
		return s.isCachedFile();
	}

	@Override
	public boolean isCachedMemory() {
		return s.isCachedMemory();
	}

	@Override
	public long length() throws IOException {
		return s.length();
	}

	@Override
	public void mark() {
		s.mark();
	}

	@Override
	public int read() throws IOException {
		return s.read();
	}

	@Override
	public int read(byte[] b) throws IOException {
		return s.read(b);
	}

	@Override
	public int read(byte[] b, int off, int len) throws IOException {
		return s.read(b, off, len);
	}

	@Override
	public int readBit() throws IOException {
		return s.readBit();
	}

	@Override
	public long readBits(int numBits) throws IOException {
		return s.readBits(numBits);
	}

	@Override
	public boolean readBoolean() throws IOException {
		return s.readBoolean();
	}

	@Override
	public byte readByte() throws IOException {
		return s.readByte();
	}

	@Override
	public void readBytes(IIOByteBuffer buf, int len) throws IOException {
		s.readBytes(buf, len);
	}

	@Override
	public char readChar() throws IOException {
		return s.readChar();
	}

	@Override
	public double readDouble() throws IOException {
		return s.readDouble();
	}

	@Override
	public float readFloat() throws IOException {
		return s.readFloat();
	}

	@Override
	public void readFully(byte[] b) throws IOException {
		s.readFully(b);
	}

	@Override
	public void readFully(byte[] b, int off, int len) throws IOException {
		s.readFully(b, off, len);
	}

	@Override
	public void readFully(short[] s1, int off, int len) throws IOException {
		s.readFully(s1, off, len);
	}

	@Override
	public void readFully(char[] c, int off, int len) throws IOException {
		s.readFully(c, off, len);
	}

	@Override
	public void readFully(int[] i, int off, int len) throws IOException {
		s.readFully(i, off, len);
	}

	@Override
	public void readFully(long[] l, int off, int len) throws IOException {
		s.readFully(l, off, len);
	}

	@Override
	public void readFully(float[] f, int off, int len) throws IOException {
		s.readFully(f, off, len);
	}

	@Override
	public void readFully(double[] d, int off, int len) throws IOException {
		s.readFully(d, off, len);
	}

	@Override
	public int readInt() throws IOException {
		return s.readInt();
	}

	@Override
	public String readLine() throws IOException {
		return s.readLine();
	}

	@Override
	public long readLong() throws IOException {
		return s.readLong();
	}

	@Override
	public short readShort() throws IOException {
		return s.readShort();
	}

	@Override
	public String readUTF() throws IOException {
		return s.readUTF();
	}

	@Override
	public int readUnsignedByte() throws IOException {
		return s.readUnsignedByte();
	}

	@Override
	public long readUnsignedInt() throws IOException {
		return s.readUnsignedInt();
	}

	@Override
	public int readUnsignedShort() throws IOException {
		return s.readUnsignedShort();
	}

	@Override
	public void reset() throws IOException {
		s.reset();
	}

	@Override
	public void seek(long pos) throws IOException {
		s.seek(pos);
	}

	@Override
	public void setBitOffset(int bitOffset) throws IOException {
		s.setBitOffset(bitOffset);
	}

	@Override
	public void setByteOrder(ByteOrder byteOrder) {
		s.setByteOrder(byteOrder);
	}

	@Override
	public int skipBytes(int n) throws IOException {
		return s.skipBytes(n);
	}

	@Override
	public long skipBytes(long n) throws IOException {
		return s.skipBytes(n);
	}
	
	/* Métodos de OutputStream */
	@Override
	public void close() throws IOException {
		s.close();
	}
	
	@Override
	public void flush() throws IOException {
		s.flush();
	}
	
	@Override
	public void write(byte b[]) throws IOException {
		s.write(b);
    }
	
	@Override
	public void write(byte[] b, int off, int len) throws IOException {
		s.write(b, off, len);
	}
	
}
