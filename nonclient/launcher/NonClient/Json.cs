using System;
using System.Collections;
using System.Collections.Generic;
using System.Globalization;
using System.Web.Script.Serialization;

namespace NonClient;

internal static class Json
{
	private static readonly JavaScriptSerializer Ser;

	static Json()
	{
		//IL_0000: Unknown result type (might be due to invalid IL or missing references)
		//IL_000a: Expected O, but got Unknown
		Ser = new JavaScriptSerializer();
		Ser.MaxJsonLength = int.MaxValue;
		Ser.RecursionLimit = 200;
	}

	public static Dictionary<string, object> Parse(string text)
	{
		return Ser.Deserialize<Dictionary<string, object>>(text);
	}

	/// <summary>Dowolny JSON: obiekt (Dictionary) albo tablica (object[]).</summary>
	public static object ParseAny(string text)
	{
		return Ser.DeserializeObject(text);
	}

	public static Dictionary<string, object> Obj(object o)
	{
		return o as Dictionary<string, object>;
	}

	public static object[] Arr(object o)
	{
		if (o is object[] result)
		{
			return result;
		}
		if (o is IList list)
		{
			object[] array = new object[list.Count];
			list.CopyTo(array, 0);
			return array;
		}
		return null;
	}

	public static object Get(Dictionary<string, object> d, params string[] keys)
	{
		object obj = d;
		foreach (string key in keys)
		{
			if (!(obj is Dictionary<string, object> dictionary) || !dictionary.ContainsKey(key))
			{
				return null;
			}
			obj = dictionary[key];
		}
		return obj;
	}

	public static string Str(Dictionary<string, object> d, params string[] keys)
	{
		object obj = Get(d, keys);
		if (obj == null)
		{
			return null;
		}
		return Convert.ToString(obj, CultureInfo.InvariantCulture);
	}

	public static long Long(Dictionary<string, object> d, params string[] keys)
	{
		object obj = Get(d, keys);
		if (obj == null)
		{
			return 0L;
		}
		try
		{
			return Convert.ToInt64(obj, CultureInfo.InvariantCulture);
		}
		catch
		{
			return 0L;
		}
	}

	public static bool Bool(Dictionary<string, object> d, params string[] keys)
	{
		object obj = Get(d, keys);
		if (obj is bool)
		{
			return (bool)obj;
		}
		if (obj is string)
		{
			return string.Equals((string)obj, "true", StringComparison.OrdinalIgnoreCase);
		}
		try
		{
			if (obj != null)
			{
				return Convert.ToBoolean(obj, CultureInfo.InvariantCulture);
			}
		}
		catch
		{
		}
		return false;
	}
}
